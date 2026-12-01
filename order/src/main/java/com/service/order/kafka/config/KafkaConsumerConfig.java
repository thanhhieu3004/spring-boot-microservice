package com.service.order.kafka.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import com.service.order.kafka.event.receive.FoodCompleteEvent;
import com.service.order.kafka.event.receive.FoodOrderCompleteEvent;
import com.service.order.kafka.event.receive.KitchenFoodSoldOutEvent;
import com.service.order.kafka.event.receive.PaymentSuccessEvent;

/**
 * Consumer có kiểu dữ liệu rõ ràng + retry exponential + DLQ.
 * Topic DLQ: {@code <topic>.dlq}.
 */
@Configuration
public class KafkaConsumerConfig {
    private static final String GROUP_ID = "order-service-group";

    @Value("${spring.kafka.bootstrap-servers:kafka:9092}")
    private String bootstrapServers;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaConsumerConfig(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, FoodCompleteEvent> foodCookedListenerFactory() {
        return buildFactory(FoodCompleteEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, FoodOrderCompleteEvent> foodOrderCompletedListenerFactory() {
        return buildFactory(FoodOrderCompleteEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, KitchenFoodSoldOutEvent> foodSoldOutListenerFactory() {
        return buildFactory(KitchenFoodSoldOutEvent.class);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentSuccessEvent> paymentSuccessListenerFactory() {
        return buildFactory(PaymentSuccessEvent.class);
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> buildFactory(Class<T> eventType) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);

        JsonDeserializer<T> valueDeserializer = new JsonDeserializer<>(eventType, false);
        valueDeserializer.addTrustedPackages("com.service.*");

        ConsumerFactory<String, T> consumerFactory = new DefaultKafkaConsumerFactory<>(props,
                new StringDeserializer(), valueDeserializer);

        ConcurrentKafkaListenerContainerFactory<String, T> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.getContainerProperties().setAckMode(ContainerProperties.AckMode.RECORD);

        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafkaTemplate,
                (record, exception) -> new TopicPartition(record.topic() + ".dlq", record.partition()));
        factory.setCommonErrorHandler(new DefaultErrorHandler(recoverer, new ExponentialBackOffWithMaxRetries(3)));

        return factory;
    }
}
