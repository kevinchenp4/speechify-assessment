package com.speechify.cache;

import com.speechify.config.CacheConfig;
import com.speechify.model.User;
import java.util.List;
import java.util.Optional;

public class UserCacheManager {
    private final LRUCache<String, User> userCache;
    private final LRUCache<String, List<User>> allUsersCache;
    private static final String ALL_USERS_KEY = "all_users";

    public UserCacheManager() {
        this.userCache = new LRUCache<>(CacheConfig.USER_CACHE_CAPACITY);
        this.allUsersCache = new LRUCache<>(CacheConfig.ALL_USERS_CACHE_CAPACITY);
    }

    public Optional<User> getUser(String userId) {
        return Optional.ofNullable(userCache.get(userId));

    }
    public Optional<List<User>> getAllUsers() {
        return Optional.ofNullable(allUsersCache.get(ALL_USERS_KEY));
    }

    public void putUser(User user) {
        if(user != null && user.getId() !=null) {
            userCache.put(user.getId(), user);
            invalidateAllUsersCache();
        }
    }

    public void putAllUsers(List<User> users) {
        if(users != null) {
            allUsersCache.put(ALL_USERS_KEY, List.copyOf(users));
            users.forEach(user-> userCache.put(user.getId(),user));
        }
    }

    public void removeUser(String userId) {
        userCache.remove(userId);
        invalidateAllUsersCache();
    }

    public void clear() {
        userCache.clear();
        allUsersCache.clear();
    }

    public void invalidateAllUsersCache() {
        allUsersCache.remove(ALL_USERS_KEY);
    }
}