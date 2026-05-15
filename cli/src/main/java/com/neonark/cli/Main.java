/* Main.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Entry point and composition root. Builds every object the CLI needs, wires them together, and starts the main
menu. After main() runs, no class new's up its own dependencies, everything was passed in here. "dependency injection
by hand" per course notes. Build order goes bottom-up: utilities first, then HTTP APIs, then services, then the menu
that depends on services. */

package com.neonark.cli;

import com.neonark.cli.api.AdminUserAPI;
import com.neonark.cli.api.CreatureAPI;
import com.neonark.cli.api.FeedingAPI;
import com.neonark.cli.api.HttpAdminUserAPI;
import com.neonark.cli.api.HttpCreatureAPI;
import com.neonark.cli.api.HttpFeedingAPI;
import com.neonark.cli.menu.MainMenu;
import com.neonark.cli.service.AdminUserService;
import com.neonark.cli.service.CreatureService;
import com.neonark.cli.service.FeedingService;
import com.neonark.cli.utility.ConsoleInput;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // ---- bottom of the dependency chain, no deps of their own ----

        Scanner scanner = new Scanner(System.in); // single Scanner for the whole program, never closed
        ConsoleInput input = new ConsoleInput(scanner); // wraps the scanner so the menu code stays clean

        // ---- HTTP API implementations, real HTTP calls to the Spring Boot backend ----
        // each API has its own client instance, no shared state between them. could be combined later if we wanted
        // to share an HttpClient instance, but separate is clearer at the composition root.

        CreatureAPI creatureApi = new HttpCreatureAPI(); // backs routes 1-6 on the menu
        FeedingAPI feedingApi = new HttpFeedingAPI(); // backs route 7
        AdminUserAPI adminUserApi = new HttpAdminUserAPI(); // backs route 8

        // ---- service layer, wraps each API with domain-level methods ----
        // services hold onto the API ref injected here, never new it themselves

        CreatureService creatureService = new CreatureService(creatureApi);
        FeedingService feedingService = new FeedingService(feedingApi);
        AdminUserService adminUserService = new AdminUserService(adminUserApi);

        // ---- top of the chain, the menu that depends on input + all three services ----

        MainMenu menu = new MainMenu(input, creatureService, feedingService, adminUserService);

        // ---- run ----
        // menu.run() loops until the user picks exit and confirms. after it returns, main() ends and the JVM exits.
        menu.run();
    }
}