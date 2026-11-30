package com.kelompok.healthapp.repository;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Gson tidak bisa membuat objek dari abstract class (Goal, Activity).
 * Adapter ini menyimpan nama subclass di field "type" lalu memakainya saat memuat data.
 */
public class PolymorphicAdapter<T> implements JsonSerializer<T>, JsonDeserializer<T> {

    private final Map<String, Class<? extends T>> types = new HashMap<>();

    public PolymorphicAdapter<T> register(Class<? extends T> clazz) {
        types.put(clazz.getSimpleName(), clazz);
        return this;
    }

    @Override
    public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject obj = context.serialize(src, src.getClass()).getAsJsonObject();
        obj.addProperty("type", src.getClass().getSimpleName());
        return obj;
    }

    @Override
    public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) {
        JsonObject obj = json.getAsJsonObject();
        if (!obj.has("type")) {
            throw new JsonParseException("Field 'type' tidak ditemukan");
        }
        String typeName = obj.get("type").getAsString();
        Class<? extends T> clazz = types.get(typeName);
        if (clazz == null) {
            throw new JsonParseException("Tipe tidak dikenal: " + typeName);
        }
        return context.deserialize(obj, clazz);
    }
}