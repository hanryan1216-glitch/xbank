package com.xbank.card.common;

import jakarta.json.JsonObject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

public class JSONUtils {
    public static String getJsonString(Object user) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.toJson(user);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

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
}
