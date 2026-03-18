package plugin.autotests.filter;

import java.util.concurrent.atomic.*;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;

public class AllureTraceIdFilter implements Filter {

    private static final Tracer TRACER;

    static {
        SdkTracerProvider provider = SdkTracerProvider.builder().build();
        OpenTelemetrySdk sdk = OpenTelemetrySdk.builder()
            .setTracerProvider(provider)
            .build();
        TRACER = sdk.getTracer("autotests");
    }

    private static final String SPAN_ID = "1111111111111111";

    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();

    private static final ThreadLocal<AtomicInteger> SPAN_COUNTER =
        ThreadLocal.withInitial(() -> new AtomicInteger(0));

    @Override
    public Response filter(
        FilterableRequestSpecification requestSpec,
        FilterableResponseSpecification responseSpec,
        FilterContext ctx
    ) {
        if (TRACE_ID.get() == null) {
            Span span = TRACER.spanBuilder("test-trace").startSpan();
            TRACE_ID.set(span.getSpanContext().getTraceId());
            span.end();

            Allure.parameter("trace-id", TRACE_ID.get());
        }

        String traceparent = String.format("00-%s-%s-01", TRACE_ID.get(), SPAN_ID);
        requestSpec.header("traceparent", traceparent);

        String method = requestSpec.getMethod();
        String path = requestSpec.getURI()
            .replace(requestSpec.getBaseUri(), "");
        Allure.step(String.format("%s %s", method, path), () -> {});

        return ctx.next(requestSpec, responseSpec);
    }

    public static void reset() {
        TRACE_ID.remove();
    }

}
