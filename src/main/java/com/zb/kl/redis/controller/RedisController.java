package com.zb.kl.redis.controller;

import com.zb.kl.common.APIResponse;
import com.zb.kl.redis.service.IRedisService;
import com.zb.kl.redis.service.impl.RedissonDistributedLocker;
import jakarta.annotation.Resource;
import lombok.Getter;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/redis")
public class RedisController {

    @Autowired
    private IRedisService redisService;
    @Resource
    private RedissonDistributedLocker locker;

    /**
     * String类型 set
     * @param key
     * @param value
     */
    @GetMapping("setStringValue")
    public APIResponse<Boolean> setStringValue(String key, String value) {
        redisService.setStringValue(key, value);
        return APIResponse.success(true);
    }

    /**
     * String类型 get
     * @param key
     * @return
     */
    @GetMapping("getStringValue")
    public APIResponse<String> getStringValue(String key) {
        return APIResponse.success(redisService.getStringValue(key));
    }

    /**
     * List类型push数据
     * @param key
     * @param value
     */
    @GetMapping("pushToList")
    public APIResponse<Boolean> pushToList(String key, String value) {
        redisService.pushToList(key, value);
        return APIResponse.success(true);
    }

    /**
     * List类型pop操作
     * @param key
     * @return
     */
    @GetMapping("popFromList")
    public APIResponse<String> popFromList(String key) {
        return APIResponse.success(redisService.popFromList(key));
    }

    /**
     * List类型取出一段下标的数据
     * @param key
     * @param start
     * @param end
     * @return
     */
    @GetMapping("getListRange")
    public APIResponse<List<String>> getListRange(String key, long start, long end) {
        return APIResponse.success(redisService.getListRange(key, start, end));
    }

    /**
     * List 查看列表元素个数
     * @param key
     * @return
     */
    @GetMapping("getListSize")
    public APIResponse<Long> getListSize(String key) {
        return APIResponse.success(redisService.getListSize(key));
    }

    /**
     * Hash 设置某个key的某个字段值
     * @param key
     * @param field
     * @param value
     */
    @GetMapping("setHashField")
    public APIResponse<Boolean> setHashField(String key, String field, String value) {
        redisService.setHashField(key, field, value);
        return APIResponse.success(true);
    }

    /**
     * Hash 获取某个key的某个字段的值
     * @param key
     * @param field
     * @return
     */
    @GetMapping("getHashField")
    public APIResponse<String> getHashField(String key, String field) {
        return APIResponse.success(redisService.getHashField(key, field));
    }

    /**
     * Hash 获取某个key的所有字段及其值
     * @param key
     * @return
     */
    @GetMapping("getAllHashFields")
    public APIResponse<Map<String, String>> getAllHashFields(String key) {
        return APIResponse.success(redisService.getAllHashFields(key));
    }

    /**
     * Hash 删除某个key下的一些字段
     * @param key
     * @param fields
     */
    @GetMapping("deleteHashField")
    public APIResponse<Boolean> deleteHashField(String key, String... fields) {
        redisService.deleteHashField(key, fields);
        return APIResponse.success(true);
    }

    /**
     * Set 向某个key添加数据
     * @param key
     * @param value
     */
    @GetMapping("addToSet")
    public APIResponse<Boolean> addToSet(String key, String value) {
        redisService.addToSet(key, value);
        return APIResponse.success(true);
    }

    /**
     * Set 获取集合中的所有成员
     * @param key
     * @return
     */
    @GetMapping("getSetMembers")
    public APIResponse<Set<String>> getSetMembers(String key) {
        return APIResponse.success(redisService.getSetMembers(key));
    }

    /**
     * Set 判断 value 元素是否是集合 key 的成员
     * @param key
     * @param value
     * @return
     */
    @GetMapping("isMemberOfSet")
    public APIResponse<Boolean> isMemberOfSet(String key, String value) {
        return APIResponse.success(redisService.isMemberOfSet(key, value));
    }

    /**
     * Set 移除某个key下的元素
     * @param key
     * @param value
     */
    @GetMapping("removeFromSet")
    public APIResponse<Boolean> removeFromSet(String key, String value) {
        redisService.removeFromSet(key, value);
        return APIResponse.success(true);
    }

    /**
     * 删除key
     * @param key
     */
    @GetMapping("deleteKey")
    public APIResponse<Boolean> deleteKey(String key) {
        redisService.deleteKey(key);
        return APIResponse.success(true);
    }

    /**
     * 设置key的过期时间
     * @param key
     * @param timeout 单位秒
     * @return
     */
    @GetMapping("expireKey")
    public APIResponse<Boolean> expireKey(String key, long timeout) {
        redisService.expireKey(key, timeout, TimeUnit.SECONDS);
        return APIResponse.success(true);
    }


    @GetMapping("lockTest")
    public void lockTest() throws InterruptedException {
        String lockKey = "inventory_lock";
        StockService stockService = new StockService();
        CountDownLatch latch = new CountDownLatch(2); // 两个线程
        Thread increaseThread = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    RLock lock = locker.lock(lockKey); // 获取锁
                    try {
                        stockService.increaseStock(); // 安全地修改共享资源
                    } finally {
                        locker.unlock(lock); // 确保释放锁
                    }
                    try {
                        System.out.println("increaseThread: " + stockService.getStock());
                        Thread.sleep(100); // 模拟业务逻辑延迟
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            } finally {
                latch.countDown();
            }
        }, "IncreaseThread");

        Thread decreaseThread = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    RLock lock = locker.lock(lockKey); // 获取锁
                    try {
                        stockService.decreaseStock(); // 安全地修改共享资源
                    } finally {
                        locker.unlock(lock); // 确保释放锁
                    }
                    try {
                        System.out.println("decreaseThread: " + stockService.getStock());
                        Thread.sleep(150); // 模拟业务逻辑延迟
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            } finally {
                latch.countDown();
            }
        }, "DecreaseThread");

        increaseThread.start();
        decreaseThread.start();

        latch.await(); // 等待所有线程完成

        System.out.println("最终库存: " + stockService.getStock());
    }

    @Getter
    private static class StockService {
        private int stock = 0;
        public void increaseStock() {
            stock++;
        }
        public void decreaseStock() {
            stock--;
        }
    }
}
