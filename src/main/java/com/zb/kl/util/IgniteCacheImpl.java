//package com.zb.kl.util;
//
//import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
//import org.springframework.stereotype.Component;
//
//import java.util.Map;
//import java.util.Set;
//
///**
// * .
// *
// * @author qianyue
// * @since 2024-09-11
// */
//
//@Component
//public class IgniteCacheImpl implements IgniteCacheAble {
//    @Override
//    public boolean delKey(String key) {
//        return false;
//    }
//
//    @Override
//    public boolean containKey(String key) {
//        return false;
//    }
//
//    @Override
//    public void delPrefix(String keyPrefix) {
//
//    }
//
//    @Override
//    public Set<String> scanKeys(String keyPrefix) {
//        return null;
//    }
//
//    @Override
//    public void addValue(String key, String value) {
//
//    }
//
//    @Override
//    public String getString(String key) {
//        return null;
//    }
//
//    @Override
//    public <V> void addSet(String key, Set<V> value) {
//
//    }
//
//    @Override
//    public <V> void addSetValue(String key, V value) {
//
//    }
//
//    @Override
//    public <V> Set<V> getSet(String key) {
//        return null;
//    }
//
//    @Override
//    public <V> boolean isMember(String key, V value) {
//        return false;
//    }
//
//    @Override
//    public <V> void delSetValue(String key, V value) {
//
//    }
//
//    @Override
//    public <K, V> void addHashValue(String key, K hashKey, V hashValue) {
//
//    }
//
//    @Override
//    public <K, V> V getHashValue(String key, K hashKey) {
//        return null;
//    }
//
//    @Override
//    public <K, V> Map<K, V> getHashEntries(String key) {
//        return null;
//    }
//
//    @Override
//    public <K, V> Set<K> getHashKeys(String key) {
//        return null;
//    }
//
//    @Override
//    public <K, V> void put(String key, Map<K, V> map) {
//
//    }
//
//    @Override
//    public <K> boolean hasHashKey(String key, K hashKey) {
//        return false;
//    }
//
//    @Override
//    public <K, V> boolean hashDel(String key, K hashKey) {
//        return false;
//    }
//
//    @Override
//    public void addObjValue(String key, Object value) {
//
//    }
//
//    @Override
//    public Object getObjValue(String key) {
//        return null;
//    }
//
//    @Override
//    public org.apache.ignite.Ignite getIgnite() {
//        return null;
//    }
//}
