package com.xbank.card.common;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.util.Map;

//convert object to json
public class JSONUtils {
    public static String getJsonString(Object user) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(user);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //get the "name" from the jsonobject
    public static String getStringValue(JsonObject jsonObject, String name) {
        boolean hasKey = jsonObject.containsKey(name);

        if (!hasKey) {
            return null;
        }

        if (jsonObject.isNull(name)) {
            return null;
        }
        String val = jsonObject.getString(name);
        if (val == null || val.isEmpty()) {
            return null;
        }

        return val;
    }

    public static Object getValue(JsonObject jsonObject, String name) {
        boolean hasKey = jsonObject.containsKey(name);

        if (!hasKey) {
            return null;
        }

        if (jsonObject.isNull(name)) {
            return null;
        }
        Map<String, Object> map = jsonToMap(jsonObject.toString());

        if (map == null || map.isEmpty()) {
            return null;
        }
        return map.get(name);
    }


    public static Map<String, Object> jsonToMap(String json) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
