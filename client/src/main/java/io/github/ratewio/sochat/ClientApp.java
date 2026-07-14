package io.github.ratewio.sochat;

import tools.jackson.databind.JsonNode;
import tools.jackson.dataformat.yaml.YAMLMapper;

import java.io.File;
import java.util.Scanner;

public class ClientApp {
    public static void main(String[] args) {
        YAMLMapper mapper = new YAMLMapper();
        JsonNode root = mapper.readTree(new File("settings-client.yml"));

        String address = root.path("connect").path("address").asString();
        int port = root.path("connect").path("port").asInt();

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = sc.nextLine();

        System.out.println("Connecting to a server...");
        try(Client client = new Client(address, port, username)){
            System.out.println("Connected.\nEnter message or /exit:");
            for(String message; !"/exit".equals(message = sc.nextLine());){
                client.say(message);
            }
        }
        System.out.println("See u later");
    }
}