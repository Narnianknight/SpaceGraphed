package com.spacegraphed.spacegraphed.util;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;

/**
 * Caches objects to JSON files. This allows persistence across server restarts
 */
public class Cache {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Serializes an object to a JSON file
     * @param pathName the path of the destination file
     * @param object the object to be cached
     */
    public static void writeToCache(String pathName, Object object) throws JacksonException, IOException {
        File file = new File("cache/" + pathName);
        file.getParentFile().mkdirs();
        file.createNewFile();
        MAPPER.writeValue(file, object);
    }

    /**
     * Deserializes an object from a JSON file
     * @param pathName the path of the source file
     * @param typeReference typeReference reference to class of {@code T}
     * @return a {@code T} matching the JSON file
     * @param <T> the type of the object the JSON represents
     * @throws JacksonException if the file cannot be read
     */
    public static <T> T readFromCache(String pathName, TypeReference<T> typeReference) throws JacksonException {
        return MAPPER.readValue(new File("cache/" + pathName), typeReference);
    }
}
