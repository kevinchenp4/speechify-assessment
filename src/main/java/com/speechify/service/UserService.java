package com.speechify;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.speechify.cache.UserCacheManager;
import com.speechify.model.User;
import com.speechify.repository.UserRepository;
import com.speechify.repository.ClientRepository;
import com.speechify.model.Client;
import com.speechify.service.CreditService;
import com.speechify.service.ValidationService;


public class UserService {
    private ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final UserCacheManager cacheManager;
    private final CreditService creditService;
    private final ValidationService validationService;
    public UserService(UserRepository userRepository,ClientRepository clientRepository, UserCacheManager cacheManager) {
        this.cacheManager = cacheManager;
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.creditService = new creditService();
        this.validationService = new ValidationService();
    }

    public CompletableFuture<Boolean> addUser(
            String firstname,
            String surname,
            String email,
            LocalDate dateOfBirth,
            String clientId) {
        return CompletableFuture.supplyAsync(() -> {
            if(!validationService.isValidUserData(firstname, surname, email) || !validationService.isValidAge(dateOfBirth)) {
                return false;
            }
            if(!validationService.isValidAge(dateOfBirth)) {
                return false;
            }
            Boolean emailExists = userRepository.existsByEmail(email).join();
            if(emailExists) {
                return false;
            }

            Optional<Client> client = clientRepository.getById(clientId).join();
            if(client.isEmpty()) {
                return false;
            }
            User user = new User();
            user.setId(UUID.randomUUID().toString());
            user.setClient(client.get());
            user.setDateOfBirth(dateOfBirth);
            user.setEmail(email);
            user.setFirstName(firstname);
            user.setSurname(surname);

            creditService.calculateCreditLimit(user,client.get());

            User savedUser = userRepository.save(user).join();
            cacheManager.putUser(savedUser);
            return savedUser != null;
            
        });
    }

    public CompletableFuture<Boolean> updateUser(User user) {
        return CompletableFuture.supplyAsync(() -> {
            
                if (user == null) {
                    return false;
                }
                boolean updated = userRepository.update(user).join();

                if(updated) {
                    cacheManager.putUser(user);
                }

                return updated;    
        });
    }

    public CompletableFuture<List<User>> getAllUsers() {
        return CompletableFuture.supplyAsync(() -> {
            Optional<List<User>> cachedUsers = cacheManager.getAllUsers();
            if(cachedUsers.isPresent()) {
                return cachedUsers.get();
            }

            List<User> users = userRepository.findAll().join();

            cacheManager.putAllUsers(users);
            return users;
        });
    }


    public CompletableFuture<User> getUserByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<List<User>> cachedUsers = cacheManager.getAllUsers();
            if(cachedUsers.isPresent()) {
                Optional<User> user = cachedUsers.get().stream()
                                .filter(u->email.equals(u.getEmail()))
                                .findFirst();
                if(user.isPresent()) {
                    return user;
                }
            }

            return userRepository.findByEmail(email).join();
        });
    }

    public CompletableFuture<User> getUserById(String id) {
        return CompletableFuture.supplyAsync(() -> {
            Optional<List<User>> cachedUser = cacheManager.getUser(id);
            if(cachedUser.isPresent()) {
                return cachedUser;
            }

            Optional<User> user = userRepository.findById(id).join();
            user.ifPresent(cacheManager::putUser);
            return user;
        });
    }

    public CompletableFuture<Boolean> deleteUser(String id) {
        return CompletableFuture.supplyAsync(() -> {
            boolean deleted = userRepository.delete(id).join();

            if(deleted) {
                cacheManager.removeUser(id);
            }
            return deleted;
        });
    }
    
        

} 