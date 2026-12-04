package com.matching.cloth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import com.matching.cloth.controllers.AddClothController;
import com.matching.cloth.controllers.ApiManagementController;

class PythonApiConnectionTests {

    private MockRestServiceServer connect(Object controller) {
        ReflectionTestUtils.setField(controller, "pythonApiBaseUrl", "http://backend:5000");
        RestTemplate client = (RestTemplate) ReflectionTestUtils.getField(controller, "restTemplate");
        return MockRestServiceServer.createServer(client);
    }

    private MockMultipartFile image() {
        return new MockMultipartFile("file", "shirt.png", "image/png", "image".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void analysisFetchesImagesInternallyAndReturnsBrowserReachableUrl() throws Exception {
        AddClothController controller = new AddClothController();
        MockRestServiceServer server = connect(controller);
        ReflectionTestUtils.setField(controller, "imageBaseUrl", "http://public-host:5000/no_bg/");

        server.expect(requestTo("http://backend:5000/cloth/remove-background"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"imagePath\":\"shirt.png\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo("http://backend:5000/cloth/classify-color"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"imageUrl\":\"http://backend:5000/no_bg/tester/shirt.png\"}"))
                .andRespond(withSuccess("[{\"color_name\":\"red\",\"percentage\":100}]", MediaType.APPLICATION_JSON));

        Map<String, Object> result = controller.analyzeImage(image(), "tester").get().getBody();
        assertEquals(true, result.get("success"));
        assertEquals("http://public-host:5000/no_bg/tester/shirt.png", result.get("imageUrl"));
        server.verify();
    }

    @Test
    void backgroundRemovalUsesConfiguredPythonService() throws Exception {
        ApiManagementController controller = new ApiManagementController();
        MockRestServiceServer server = connect(controller);
        server.expect(requestTo("http://backend:5000/cloth/remove-background"))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        assertEquals(true, controller.removeBackground(image(), "tester").get().getBody().get("success"));
        server.verify();
    }

    @Test
    void classificationUsesConfiguredPythonService() throws Exception {
        ApiManagementController controller = new ApiManagementController();
        MockRestServiceServer server = connect(controller);
        server.expect(requestTo("http://backend:5000/cloth/classify-color"))
                .andRespond(withSuccess("{\"success\":true}", MediaType.APPLICATION_JSON));

        assertEquals(true, controller.classifyClothColor(Map.of("imageUrl", "http://backend:5000/no_bg/tester/shirt.png"))
                .get().getBody().get("success"));
        server.verify();
    }
}
