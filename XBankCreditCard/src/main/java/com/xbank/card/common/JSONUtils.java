package com.xbank.card.common;

import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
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

    public static <T extends Object> T getValue(JsonObject jsonObject, String name) {
        return (T)getObjectValue(jsonObject, name);
    }

    public static Object getObjectValue(JsonObject jsonObject, String name) {
        Object retval = null;
        boolean hasKey = jsonObject.containsKey(name);

        if (!hasKey) {
            return null;
        }

        if (jsonObject.isNull(name)) {
            return null;
        }

        JsonValue val = jsonObject.get(name);
        JsonValue.ValueType valType = val.getValueType();
        switch(valType) {
            case NUMBER:
                JsonNumber num = (JsonNumber)val;
                if (num.isIntegral()) {
                    retval = num.longValue();
                } else {
                    retval = num.bigDecimalValue();
                }
                break;
            case STRING:
                retval = ((JsonString)val).getString();
                break;
        }

        return retval;
    }


    public static Map<String, Object> jsonToMap(String json) {
        try (Jsonb jsonb = JsonbBuilder.create()) {
            return jsonb.fromJson(json, Map.class);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
