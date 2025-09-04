package com.api.automation;


import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.ThreadLocalRandom;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


public class SmokeTest {

    private ReadEnvironment element = ReadEnvironment.getInstance();

    public CommonMethods commonMethods;
    int randomNumber;
    String generatedString;

    @BeforeSuite(alwaysRun = true)
    public void init() {
        commonMethods = new CommonMethods();
        randomNumber = Math.abs(ThreadLocalRandom.current().nextInt());
        generatedString = RandomStringUtils.randomAlphabetic(10);
    }

    @Test(priority = 1)
    public void postCall_CreatePet() throws IOException {
        String content = new String(Files.readAllBytes(Paths.get("src/test/resources/payloads/postcall.json")));
        // InputStream is = new FileInputStream();
        JSONObject jbody = new JSONObject(content);

        jbody.put("id", randomNumber);
        jbody.put("name", generatedString);
        Response output = commonMethods.postCall(element.getElement("baseURl") + element.getElement("getPet"), jbody.toString());
        JsonPath jsnPath = output.jsonPath();
        System.out.println("Response  " + output.asString());

        assertThat(output.statusCode(), equalTo(200));
        assertThat(randomNumber, equalTo(jsnPath.get("id")));
        assertThat(jbody.get("name"), equalTo(jsnPath.get("name")));

    }

    @Test(priority = 2)
    public void getfindByStatus() {
        Response output = commonMethods.getCall(element.getElement("baseURl") + element.getElement("findByStatus_endpoint") + "available", commonMethods.getCallHeaders());

        assertThat(output.statusCode(), equalTo(200));


        Assert.assertTrue(output.asString().contains("doggie"), "doggie not available in json array");
        String schemaPath = "src/test/resources/schema/findByStatus.json";
        try {
            commonMethods.validateJson(schemaPath, output.asString());
        } catch (Exception e) {
            e.printStackTrace();
            Assert.fail("Scema validation failed");
        }
    }

    @Test(priority = 3)
    public void getPetById() {

        Response output = commonMethods.getCall(element.getElement("baseURl") + element.getElement("getPet") + "/" + randomNumber, commonMethods.getCallHeaders());

        assertThat(output.statusCode(), equalTo(200));
         JsonPath jsnPath = output.jsonPath();

        Assert.assertTrue(output.asString().contains(jsnPath.get("name")), "Max not available in json array");


    }

    @Test(priority = 4)
    public void postCall_Image_Upload() throws IOException {

        Response output = commonMethods.postCall_Image(element.getElement("baseURl") + element.getElement("getPet") + "/" + randomNumber + "/uploadImage", "C:\\Users\\pawan\\Downloads\\api_automation\\src\\test\\resources\\extras\\Capture.PNG");

        System.out.println("Response  " + output.asString());
        assertThat(output.statusCode(), equalTo(200));
        assertThat(output.asString(), containsString("200"));

    }

    @Test(priority = 5)
    public void putCall_updatePet() throws IOException {
        String newName=RandomStringUtils.randomAlphabetic(10);
        String content = new String(Files.readAllBytes(Paths.get("src/test/resources/payloads/postcall.json")));

        JSONObject jbody = new JSONObject(content);

        jbody.put("id", randomNumber);
        jbody.put("name", newName);
        Response output = commonMethods.putCall(element.getElement("baseURl") + element.getElement("getPet"), jbody.toString());
        JsonPath jsnPath = output.jsonPath();
        System.out.println("Response  " + output.asString());

        assertThat(output.statusCode(), equalTo(200));
        assertThat(randomNumber, equalTo(jsnPath.get("id")));
        assertThat(newName, equalTo(jsnPath.get("name")));

    }
}
