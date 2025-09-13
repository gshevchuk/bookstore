package utils;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class ApiClient {
    protected final RequestSpecification spec;

    public ApiClient() {
        spec = new RequestSpecBuilder()
                .setBaseUri(ConfigUtil.getBaseUrl())
                .setContentType(ContentType.JSON)
                .addFilter(new RequestLoggingFilter(LogDetail.ALL))
                .addFilter(new ResponseLoggingFilter(LogDetail.ALL))
                .build();
    }

    protected Response get(String path) {
        return RestAssured.given().spec(spec).when().get(path);
    }

    protected Response post(String path, Object body) {
        return RestAssured.given().spec(spec).body(body).when().post(path);
    }

    protected Response put(String path, Object body) {
        return RestAssured.given().spec(spec).body(body).when().put(path);
    }

    protected Response delete(String path) {
        return RestAssured.given().spec(spec).when().delete(path);
    }
}
