package cn.chenjiong.jcrpc.proxy;

import cn.chenjiong.jcrpc.RpcApplication;
import cn.chenjiong.jcrpc.config.RpcConfig;
import cn.chenjiong.jcrpc.constant.RpcConstant;
import cn.chenjiong.jcrpc.fault.retry.RetryStrategy;
import cn.chenjiong.jcrpc.fault.retry.RetryStrategyFactory;
import cn.chenjiong.jcrpc.fault.tolerant.TolerantStrategy;
import cn.chenjiong.jcrpc.fault.tolerant.TolerantStrategyFactory;
import cn.chenjiong.jcrpc.loadbalancer.LoadBalancer;
import cn.chenjiong.jcrpc.loadbalancer.LoadBalancerFactory;
import cn.chenjiong.jcrpc.model.RpcRequest;
import cn.chenjiong.jcrpc.model.RpcResponse;
import cn.chenjiong.jcrpc.model.ServiceMetaInfo;
import cn.chenjiong.jcrpc.registry.Registry;
import cn.chenjiong.jcrpc.registry.RegistryFactory;
import cn.chenjiong.jcrpc.serializer.Serializer;
import cn.chenjiong.jcrpc.serializer.SerializerFactory;
import cn.chenjiong.jcrpc.server.tcp.VertxTcpClient;
import cn.hutool.core.collection.CollUtil;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;

/**
 * 服务代理（JDK 动态代理）
 */
public class ServiceProxy implements InvocationHandler {
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 指定序列化器
        Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());

        // 构造请求
        String serviceName = method.getDeclaringClass().getName();
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(serviceName)
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
//            // 序列化
//            byte[] bodyBytes = serializer.serialize(rpcRequest);
        // 发送请求
        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
        // 获取注册中心的实例
        Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
        ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
        serviceMetaInfo.setServiceName(serviceName);
        serviceMetaInfo.setServiceVersion(RpcConstant.DEFAULT_SERVICE_VERSION);
        // 在注册中心中发现需要的服务信息
        List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscovery(serviceMetaInfo.getServiceKey());
        if (CollUtil.isEmpty(serviceMetaInfoList)) {
            throw new RuntimeException("Service hasn't been registered");
        }
        // 根据服务信息拿到服务地址
//            ServiceMetaInfo selectedServiceMetaInfo = serviceMetaInfoList.get(0);
        // 发送http请求
//            String url = selectedServiceMetaInfo.getServiceAddress();
//            try(HttpResponse httpResponse = HttpRequest.post(url)
//                    .body(bodyBytes)
//                    .execute()) {
//                byte[] result = httpResponse.bodyBytes();
//                RpcResponse rpcResponse = serializer.deserialize(result, RpcResponse.class);
//                return rpcResponse.getData();
//            }
        // 负载均衡
        LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
        HashMap<String, Object> requestParam = new HashMap<>();
        requestParam.put("methodName", rpcRequest.getMethodName());
        ServiceMetaInfo selectedServiceMetaInfo = loadBalancer.select(requestParam, serviceMetaInfoList);

        // rpc 请求
        // 使用重试机制
        RpcResponse rpcResponse;
        try {
            RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetryStrategy());
            rpcResponse = retryStrategy.doRetry(() ->
                    VertxTcpClient.doRequest(rpcRequest, selectedServiceMetaInfo)
            );
        } catch (Exception e) {
            // 容错机制
            TolerantStrategy tolerantStrategy = TolerantStrategyFactory.getInstance(rpcConfig.getTolerantStrategy());
            rpcResponse = tolerantStrategy.doTolerant(null, e);
        }
        return rpcResponse.getData();
    }
}
