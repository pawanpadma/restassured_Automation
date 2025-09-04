package com.api.automation;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CommonMethods {
    private ReadEnvironment element = ReadEnvironment.getInstance();


    public Response getCall(String endpoint,HashMap headers) {

        Response r = given().
                headers(headers).
                when().
                get(endpoint);
        return r;

    }

    public Response postCall_Image(String endpoint,String path) {

        Response r = given().
                headers("Content-Type","multipart/form-data").
                multiPart("file", new File(path)).
                when().
                post(endpoint);
        return r;
    }

    public Response postCall(String endpoint,String jsonBody) {

        Response r = given().headers(postCallHeaders())
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .and()
                .body(jsonBody)
                .when()
                .post(endpoint);
        return r;
    }

    public Response putCall(String endpoint,String jsonBody) {

        Response r = given().headers(postCallHeaders())
                .accept(ContentType.JSON)
                .contentType(ContentType.JSON)
                .and()
                .body(jsonBody)
                .when()
                .put(endpoint);
        return r;
    }
    public HashMap getCallHeaders() {
        HashMap<String, String> map = new HashMap<>();
        map.put("content-type", "application/json ");
       // map.put("Authroization","dfdfdfdfdsereihrewfds");
        return map;
    }

    public HashMap postCallHeaders() {
        HashMap<String, String> map = new HashMap<>();
        map.put("x-api-key", "JeWpgWEtsT6LsWaPsdJNf3cUbF6zlm5P7CFac8GS");
        return map;
    }

    public void validateJson(String jsonSchemaPath, String jsonFilePath) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        JsonNode jsonSchema = mapper.readTree(new File(jsonSchemaPath));
        JsonNode jsonData = mapper.readTree(jsonFilePath);

        JsonSchemaFactory factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
        JsonSchema schema = factory.getSchema(jsonSchema);

        Set<ValidationMessage> errors = schema.validate(jsonData);

        if (errors.size() > 0) {
            String messages = errors.stream()
                    .map(ValidationMessage::getMessage)
                    .collect(Collectors.joining("\n"));

            throw new RuntimeException("Schema validation errors\n" + messages);

        }
    }
}
