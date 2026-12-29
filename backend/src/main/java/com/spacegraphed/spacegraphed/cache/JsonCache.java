package com.spacegraphed.spacegraphed.cache;

import org.springframework.util.FileSystemUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.function.Supplier;

/**
 * Caches objects to JSON files. This allows persistence across server restarts.
 *
 * <p>
 * Space Graphed keeps two levels of caching.
 * The raw data from GCAT is cached so the dataset can be rebuilt if building it from scratch fails in the future.
 * The resources accessible to the REST API are cached to prevent unnecessary computation
 */
public class JsonCache {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /**
     * Serializes an object to a JSON file
     *
     * @param pathName the path of the destination file
     * @param object the object to be cached
     * @throws JacksonException if the file cannot be written
     * @throws IOException if an I/O error occurred
     */
    public static void writeToCache(String pathName, Object object) throws IOException, JacksonException  {
        File file = new File("cache/" + pathName);
        file.getParentFile().mkdirs();
        file.createNewFile();
        MAPPER.writeValue(file, object);
    }

    /**
     * Deserializes an object from a JSON file
     *
     * @param pathName the path of the source file
     * @param typeReference reference to class of {@code T}
     * @return a {@code T} matching the JSON file
     * @param <T> the type of the object the JSON represents
     * @throws JacksonException if the file cannot be read
     * @throws IOException if an I/O error occurred
     */
    public static <T> T readFromCache(String pathName, TypeReference<T> typeReference) throws IOException, JacksonException {
        File file = new File("cache/" + pathName);
        file.getParentFile().mkdirs();
        file.createNewFile();
        return MAPPER.readValue(file, typeReference);
    }

    /**
     * Deserializes an object from a JSON file if it exists.
     * Otherwise, it gets the object from a given function and writes it to the cache
     *
     * @param pathName the path of the source file
     * @param typeReference reference to class of {@code T}
     * @param supplier a function taking no arguments returning the object if it is not cached
     * @return the cached object
     * @param <T> the type of the object the JSON represents
     */
    public static <T> T get(String pathName, TypeReference<T> typeReference, Supplier<T> supplier) {
        try {
            return JsonCache.readFromCache(pathName, typeReference);
        } catch (IOException | JacksonException e) {
            T object = supplier.get();
            try {
                JsonCache.writeToCache(pathName, object);
            } catch (IOException | JacksonException ex) {
                ex.printStackTrace();
            }
            return object;
        }
    }

    /**
     * Invalidates a cached file or directory
     *
     * @param pathName the path of the file or directory to be deleted
     */
    public static void deleteCache(String pathName) {
        File file = new File("cache/" + pathName);
        FileSystemUtils.deleteRecursively(file);
    }
}
