package cn.chenjiong.example.provider;

import cn.chenjiong.example.common.service.UserService;
import cn.chenjiong.jcrpc.registry.LocalRegistry;
import cn.chenjiong.jcrpc.server.VertxHttpServer;

/**
 * 简易服务提供示例
 */
public class EasyProviderExample {
    public static void main(String[] args) {
        // 注册服务
        LocalRegistry.registry(UserService.class.getName(), UserServiceImpl.class);

        // 启动 web 服务
        VertxHttpServer httpServer = new VertxHttpServer();
        httpServer.doStart(8080);
    }
}
