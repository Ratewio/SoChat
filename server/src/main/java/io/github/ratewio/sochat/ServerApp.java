package io.github.ratewio.sochat;


import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.File;
import java.util.Scanner;

public class ServerApp {
    public static void main(String[] args) {
        YAMLMapper mapper = new YAMLMapper();
        JsonNode root = mapper.readTree(new File("settings-server.yml"));

        int port = root.path("host").path("port").asInt();

        try (Server server = new Server(port)) {
            Scanner scanner = new Scanner(System.in);
            for (String input; !"/stop".equals(input = scanner.nextLine()); ) {
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}