package com.speechify.repository;

import com.speechify.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class JsonUserRepository implements UserRepository {
    private static final String DB_FILE = "src/main/resources/db.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonUserRepository() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.findAndRegisterModules();
    }

    @Override
    public CompletableFuture<Optional<User>> findById(String id) {
        return CompletableFuture.supplyAsync(()-> {
            try {
                List<User> allUsers = readAllUsersFromFile();
                return allUsers.stream()
                        .filter(user -> user.getId() !=null && user.getId().equals(id))
                        .findFirst();
            } catch(IOException e) {
                System.err.println("Error reading user by ID:" + e.getMessage());
                return Optional.empty();
            }
        })
    }

    @Override
    public CompletableFuture<Optional<User>> findByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<User> allUsers = readAllUsersFromFile();
                return allUsers.stream()
                                .filter(user -> email.equals(user.getEmail()))
                                .findFirst();
            } catch (IOException e) {
                System.err.println("Error reading users by email:" + e.getMessage());
                return Optional.empty();
            }
        })
    }

    @Override
    public CompletableFuture<List<User>> findAll() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return readAllUsersFromFile();
            } catch (IOException e) {
                System.err.println("Error reading all users:" + e.getMessage());
                return new ArrayList<>();
            }
        });
    }

    @Override
    public CompletableFuture<User> save(User user) {
        return CompletableFuture.supplyAsync(()-> {
            try {
                List<User> allUsers = readAllUsersFromFile();
                allUsers.add(user);
                writeAllUsersToFile(allUsers);
                return user;
            } catch (IOException e) {
                throw new RuntimeException("faild to save user",e.getMessage(),e);
            }
        });
    }

    @Override
    public CompletableFuture<Boolean> update(User user) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<User> allUsers = readAllUsersFromFile();
                boolean found = false;
                
                for(int i = 0; i< allUsers.size(); i++) {
                    User existingUser = allUsers.get(i);
                    if(existingUser.getId() != null && existingUser.getId().equals(user.getId())) {
                        allUsers.set(i, user);
                        found = true;
                        break;
                    }
                }

                if(found) {
                    writeAllUsersToFile(allUsers);
                }
                return found;
            } catch (IOException e) {
                System.err.println("Error updating user:" + e.getMessage());
                return false;
            }
        });
    }

    @Override
    public CompletableFuture<Boolean> delete(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<User> allUsers  = readAllUsersFromFile();
                boolean removed = allUsers.removeIf(user ->user.getId()!= null && user.getId().equals(id));

                if(removed) {
                    writeAllUsersToFile(allUsers);
                }
                return removed;
            } catch (IOException e) {
                System.err.println("Error deleting user:" + e.getMessage());
                return false;
            }
        });
    }

    private List<User> readAllUsersFromFile() throws IOException {
        File dbFile = new File(DB_FILE);
        if(!dbFile.exists()) {
            ObjectNode root = objectMapper.createObjectNode();
            root.putArray("users");
            objectMapper.writeValue(dbFile, root);
            return new ArrayList<>();
        }
        ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
        ArrayNode users = (ArrayNode) root.get("users");
        List<User> userList = new ArrayList<>();

        for(int i = 0; i< users.size(); i++) {
            try {
                User user = objectMapper.treeToValue(users.get(i), User.class);
                userList.add(user);
            } catch (Exception e) {
                System.err.println("Error parsing user at index" + i + ": " +e.getMessage());
                userList.add(user);
            }
        }
        return userList;
    }
    @Override
    private CompletableFuture<Boolean> existsByEmail(String email) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                List<User> allUsers  = readAllUsersFromFile();
                
                return allUsers.stream().anyMatch(user -> email.equals(users.getEmail()));
            } catch (IOException e) {
                System.err.println("Error checking email existence:" + e.getMessage());
                return false;
            }
        });
    }

    private void writeAllUsersToFile(List<User> users) throws IOException {
        File dbFile = new File(DB_FILE);
        ObjectNode root = objectMapper.createObjectNode();
        ArrayNode usersArray = root.putArray("users");

        for (User user : users) {
            usersArray.add(objectMapper.valueToTree(user));
        }

        objectMapper.writeValue(dbFile, root);
    }
}
