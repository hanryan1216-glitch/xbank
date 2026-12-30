package com.xbank.card.common;

import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.math.BigDecimal;
import java.util.Map;

// 在 Java 对象和 JSON 文本之间转换
public class JSON工具 {
    public static String 序列化(Object 对象) {
        try (Jsonb 转换器 = JsonbBuilder.create()) {
            return 转换器.toJson(对象);
        } catch (Exception 异常) {
            throw new RuntimeException(异常);
        }
    }

    public static BigDecimal 读取十进制数(JsonObject 请求对象, String 字段名) {
        if (!请求对象.containsKey(字段名) || 请求对象.isNull(字段名)) return null;
        return 请求对象.getJsonNumber(字段名).bigDecimalValue();
    }

    public static <类型> 类型 读取字段(JsonObject 请求对象, String 字段名) {
        return (类型)读取字段值(请求对象, 字段名);
    }

    public static Object 读取字段值(JsonObject 请求对象, String 字段名) {
        Object 返回值 = null;
        boolean 包含字段 = 请求对象.containsKey(字段名);

        if (!包含字段) {
            return null;
        }

        if (请求对象.isNull(字段名)) {
            return null;
        }

        JsonValue 字段值 = 请求对象.get(字段名);
        JsonValue.ValueType 值类型 = 字段值.getValueType();
        switch(值类型) {
            case NUMBER:
                JsonNumber 数值 = (JsonNumber)字段值;
                if (数值.isIntegral()) {
                    返回值 = 数值.longValue();
                } else {
                    返回值 = 数值.bigDecimalValue();
                }
                break;
            case STRING:
                返回值 = ((JsonString)字段值).getString();
                break;
        }

        return 返回值;
    }

    public static Map<String, Object> 解析为映射(String 文本) {
        try (Jsonb 转换器 = JsonbBuilder.create()) {
            return 转换器.fromJson(文本, Map.class);
        } catch (Exception 异常) {
            throw new RuntimeException(异常);
        }

    }
}
