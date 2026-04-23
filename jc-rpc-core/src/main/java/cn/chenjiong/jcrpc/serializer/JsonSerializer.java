package cn.chenjiong.jcrpc.serializer;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 基于 Hutool 的 JSON 序列化器实现
 * <p>
 * 使用说明：
 * - 序列化：将 Java 对象转换为 JSON 字符串，再转为 UTF-8 字节数组
 * - 反序列化：将 UTF-8 字节数组转为 JSON 字符串，再转为 Java 对象
 *
 */
public class JsonSerializer implements Serializer {

    /**
     * 序列化对象为字节数组
     *
     * @param object 待序列化的对象
     * @param <T>    对象类型
     * @return 序列化后的字节数组（UTF-8 编码的 JSON 字符串）
     * @throws IOException 序列化异常
     */
    @Override
    public <T> byte[] serialize(T object) throws IOException {
        if (object == null) {
            return new byte[0];
        }

        try {
            // 使用 Hutool 将对象转换为 JSON 字符串
            String jsonStr = JSONUtil.toJsonStr(object);
            // 转为 UTF-8 字节数组
            return jsonStr.getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IOException("JSON serialization failed: " + e.getMessage(), e);
        }
    }

    /**
     * 反序列化字节数组为 Java 对象
     *
     * @param bytes 待反序列化的字节数组（UTF-8 编码的 JSON 字符串）
     * @param type  目标类型
     * @param <T>   目标类型
     * @return 反序列化后的 Java 对象
     * @throws IOException 反序列化异常
     */
    @Override
    public <T> T deserialize(byte[] bytes, Class<T> type) throws IOException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }

        try {
            // 将字节数组转为 UTF-8 字符串
            String jsonStr = new String(bytes, StandardCharsets.UTF_8);

            // 空字符串处理
            if (StrUtil.isBlank(jsonStr)) {
                return null;
            }

            // 使用 Hutool 将 JSON 字符串转换为 Java 对象
            return JSONUtil.toBean(jsonStr, type);
        } catch (Exception e) {
            throw new IOException("JSON deserialization failed: " + e.getMessage(), e);
        }
    }
}