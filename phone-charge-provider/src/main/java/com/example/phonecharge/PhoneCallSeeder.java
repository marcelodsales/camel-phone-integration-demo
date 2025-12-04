package com.example.phonecharge;

import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@ApplicationScoped
public class PhoneCallSeeder {

    private static final int CALLS_PER_PHONE = 100;

    @Inject
    PhoneCallRepository repository;

    void onStart(@Observes StartupEvent event) {
        seedPhoneCalls();
    }

    @Transactional
    void seedPhoneCalls() {
        List<String> phoneNumbers = loadPhoneNumbers();
        List<PhoneCall> allCalls = generateAllCalls(phoneNumbers);
        for (PhoneCall call : allCalls) {
            repository.save(call);
        }
    }

    List<String> loadPhoneNumbers() {
        try (Stream<String> lines = new java.io.BufferedReader(
                new java.io.InputStreamReader(
                        Thread.currentThread()
                                .getContextClassLoader()
                                .getResourceAsStream("phone-numbers.txt"))).lines()) {
            List<String> numbers = lines
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (numbers.isEmpty()) {
                throw new IllegalStateException("No phone numbers found in phone-numbers.txt");
            }
            return numbers;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load phone numbers from phone-numbers.txt", e);
        }
    }

    List<PhoneCall> generateAllCalls(List<String> phoneNumbers) {
        List<PhoneCall> result = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<List<PhoneCall>>> futures = new ArrayList<>();
            for (String phoneNumber : phoneNumbers) {
                futures.add(executor.submit(() -> generateCallsForNumber(phoneNumber, CALLS_PER_PHONE)));
            }
            for (Future<List<PhoneCall>> future : futures) {
                result.addAll(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Phone call seeding interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Phone call seeding failed", e);
        }
        return result;
    }

    List<PhoneCall> generateCallsForNumber(String phoneNumber, int count) {
        List<PhoneCall> calls = new ArrayList<>(count);
        Random random = new Random(phoneNumber.hashCode());
        LocalDateTime now = LocalDateTime.now();
        for (int i = 0; i < count; i++) {
            PhoneCall call = new PhoneCall();
            call.setPhoneNumber(phoneNumber);
            LocalDateTime startTime = now
                    .minusDays(random.nextInt(30))
                    .minusHours(random.nextInt(24))
                    .minusMinutes(random.nextInt(60));
            call.setStartTime(startTime);
            long duration = 30 + random.nextInt(570);
            call.setDurationSeconds(duration);
            BigDecimal seconds = BigDecimal.valueOf(duration);
            BigDecimal cost = seconds
                    .multiply(BigDecimal.valueOf(0.0025))
                    .setScale(4, RoundingMode.HALF_UP);
            call.setCost(cost);
            calls.add(call);
        }
        return calls;
    }
}


