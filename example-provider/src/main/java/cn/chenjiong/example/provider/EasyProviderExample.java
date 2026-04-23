package cn.chenjiong.example.provider;

import cn.chenjiong.example.common.service.UserService;
import cn.chenjiong.jcrpc.RpcApplication;
import cn.chenjiong.jcrpc.config.RpcConfig;
import cn.chenjiong.jcrpc.registry.LocalRegistry;
import cn.chenjiong.jcrpc.server.VertxHttpServer;

/**
 * 简易服务提供示例
 */
public class EasyProviderExample {
    public static void main(String[] args) {
        // RPC 框架初始化
        RpcApplication.init();

        // 注册服务
//        // 1. 获取 RpcConfig
        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
//        // 2. 由注册工厂获取注册中心实例
//        Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
//        // 3. 构造需要注册服务的对象
//        ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
//        serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
//        serviceMetaInfo.setServiceName(UserService.class.getName());
//        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
//        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
//        // 4. 注册服务
//        try {
//            registry.register(serviceMetaInfo);
//        } catch (Exception e) {
//            throw new RuntimeException("Service Register Failure");
//        }
        // 本地注册
        LocalRegistry.register(UserService.class.getName(), UserServiceImpl.class);

        // 启动 web 服务
        VertxHttpServer httpServer = new VertxHttpServer();
        httpServer.doStart(rpcConfig.getServerPort());
    }
}
