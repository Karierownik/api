package pl.lodz.p.it.ssbd2025.ssbd01.utils.resolvers;

import java.util.LinkedHashMap;
import java.util.Map;

public class ProblemDetailsBuilder {

    private static final Map<String, Object> problemDetails = new LinkedHashMap<>();


    public ProblemDetailsBuilder type(String type) {
        problemDetails.put("type", type);
        return this;
    }

    public ProblemDetailsBuilder title(String title) {
        problemDetails.put("title", title);
        return this;
    }

    public ProblemDetailsBuilder detail(String detail) {
        problemDetails.put("detail", detail);
        return this;
    }

    public ProblemDetailsBuilder exception(String exceptionSimpleName) {
        problemDetails.put("exception", exceptionSimpleName);
        return this;
    }

    public ProblemDetailsBuilder status(int status) {
        problemDetails.put("status", status);
        return this;
    }

    public ProblemDetailsBuilder instance(String instance) {
        problemDetails.put("instance", instance);
        return this;
    }

    public ProblemDetailsBuilder message(String message) {
        problemDetails.put("message", message);
        return this;
    }


    public Map<String, Object> build() {
        return problemDetails;
    }

}
