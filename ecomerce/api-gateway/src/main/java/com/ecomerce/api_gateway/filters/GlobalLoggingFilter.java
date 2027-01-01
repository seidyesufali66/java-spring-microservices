package com.ecomerce.api_gateway.filters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component  //from stereotype
public class GlobalLoggingFilter implements GlobalFilter, Ordered {
    private static final Logger log = LoggerFactory.getLogger(GlobalLoggingFilter.class);

    //Implementing the filter() Method (Pre & Post Logging)
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        // Pre-Filter Execution (Before Passing to Microservices)
        log.info("Logging from global pre: {}",exchange.getRequest().getURI());

        //Calling the Next Filter in the Chain
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {

            // Post-Filter Execution (After Receiving Response from Microservices)
            log.info("Logging from global post: {}",exchange.getResponse().getStatusCode());
        }));
    }

    @Override
    public int getOrder() {  // to set execution priority (5)
        return 5;
    }
}