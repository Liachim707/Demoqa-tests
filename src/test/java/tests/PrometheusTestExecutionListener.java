package tests;

import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.Gauge;
import io.prometheus.client.exporter.PushGateway;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.engine.TestExecutionResult;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Собирает итоговые показатели JUnit 5 и отправляет их в Prometheus Pushgateway.
 * Pushgateway должен быть запущен на localhost:9091.
 */
public class PrometheusTestExecutionListener implements TestExecutionListener {

    private final AtomicInteger passed = new AtomicInteger();
    private final AtomicInteger failed = new AtomicInteger();
    private final AtomicInteger skipped = new AtomicInteger();

    private Instant startedAt;
    private long startedAtMillis;

    @Override
    public void testPlanExecutionStarted(TestPlan testPlan) {
        passed.set(0);
        failed.set(0);
        skipped.set(0);
        startedAt = Instant.now();
        startedAtMillis = System.currentTimeMillis();
    }

    @Override
    public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
        if (!testIdentifier.isTest()) {
            return;
        }

        switch (testExecutionResult.getStatus()) {
            case SUCCESSFUL -> passed.incrementAndGet();
            case FAILED -> failed.incrementAndGet();
            case ABORTED -> skipped.incrementAndGet();
        }
    }

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        double durationSeconds = (System.currentTimeMillis() - startedAtMillis) / 1000.0;

        CollectorRegistry registry = new CollectorRegistry();
        Gauge.build()
                .name("demoqa_tests_passed")
                .help("Количество успешно завершившихся тестов в последнем запуске.")
                .register(registry)
                .set(passed.get());
        Gauge.build()
                .name("demoqa_tests_failed")
                .help("Количество упавших тестов в последнем запуске.")
                .register(registry)
                .set(failed.get());
        Gauge.build()
                .name("demoqa_tests_skipped")
                .help("Количество прерванных тестов в последнем запуске.")
                .register(registry)
                .set(skipped.get());
        Gauge.build()
                .name("demoqa_tests_duration_seconds")
                .help("Длительность последнего запуска тестов в секундах.")
                .register(registry)
                .set(durationSeconds);
        Gauge.build()
                .name("demoqa_tests_last_run_timestamp_seconds")
                .help("Unix-время завершения последнего запуска тестов.")
                .register(registry)
                .set(Instant.now().getEpochSecond());

        try {
            new PushGateway("localhost:9091").pushAdd(registry, "demoqa_tests");
            System.out.println("Метрики тестов отправлены в Prometheus Pushgateway.");
        } catch (Exception exception) {
            System.err.println("Не удалось отправить метрики в Pushgateway. "
                    + "Запустите Docker Compose, если требуется мониторинг: "
                    + exception.getMessage());
        }
    }
}