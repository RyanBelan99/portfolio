package dev.ryanbelan.portfolio.projects.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import dev.ryanbelan.portfolio.projects.client.GitHubUnavailableException;

/** Errors as RFC 9457 problem details. */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(GitHubUnavailableException.class)
    ProblemDetail gitHubUnavailable(GitHubUnavailableException e) {
        log.error("GitHub unavailable and nothing cached", e);
        var problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "GitHub is unavailable; try again shortly.");
        problem.setTitle("GitHub unavailable");
        return problem;
    }
}
