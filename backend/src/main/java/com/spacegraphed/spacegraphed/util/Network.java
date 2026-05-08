package com.spacegraphed.spacegraphed.util;

import com.spacegraphed.spacegraphed.SpaceGraphedApplication;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Network {

    /**
     * Sends an HTTP request and returns a response
     *
     * @param uri HTTP request URI
     * @return an HTTP response
     */
    private static HttpResponse<String> getRequest(String uri) {
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(uri)).build();
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Obtains a list of data from GCAT, removes the headers, and strips the whitespace from all the elements
     * @param url The URL of the TSV file to download
     * @return the list of cleaned data
     */
    public static ArrayList<List<String>> getGcatData(String url) {
        String file = getRequest(url).body();
        ArrayList<List<String>> data = new ArrayList<>();

        BufferedReader reader = new BufferedReader(new StringReader(file));
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("#")) {
                    if (line.matches("# Updated .+")) {
                        VagueDate date = VagueDate.parse(line.split("# Updated ")[1]);
                        if (SpaceGraphedApplication.gcatLastUpdate.isBefore(date)) {
                            SpaceGraphedApplication.gcatLastUpdate = date;
                        }
                    }
                    continue;
                }
                data.add(Arrays.stream(line.split("\t")).map(String::strip).toList());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }
}

