/* MainMenu.java
Author: Jacquelynn Angst
Course: Modern Programming
Project: Neon Ark Creature Management
Purpose: Top-level menu loop for the CLI. Prints the main menu, reads the users choice, routes to the right handler.
Each handler talks to the appropriate service which talks to its HTTP API. Confirmation prompts on rename (4), remove (5),
and exit (0) per capstone instructions. One menu option = one HTTP request, no batching, no caching. Table output is
delegated to TableFormatter so the menu code stays focused on flow and prompts. */

package com.neonark.cli.menu;

import com.neonark.cli.model.Creature;
import com.neonark.cli.model.FeedingResponse;
import com.neonark.cli.model.UserAdmin;
import com.neonark.cli.service.AdminUserService;
import com.neonark.cli.service.ConflictException;
import com.neonark.cli.service.CreatureService;
import com.neonark.cli.service.FeedingService;
import com.neonark.cli.utility.ConsoleInput;
import com.neonark.cli.utility.TableFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainMenu {

    // dependencies passed in from Main.java composition root
    private final ConsoleInput input; // reads user input
    private final CreatureService creatureService; // talks to /api/creatures routes
    private final FeedingService feedingService; // talks to /api/feedings
    private final AdminUserService adminUserService; // talks to /api/admin/users

    public MainMenu(ConsoleInput input, CreatureService creatureService,
                    FeedingService feedingService, AdminUserService adminUserService) {
        this.input = input; // stash for use in run() and handler methods
        this.creatureService = creatureService;
        this.feedingService = feedingService;
        this.adminUserService = adminUserService;
    }

    /* Main loop. Runs until the user picks Exit (option 0) and confirms. Each iteration prints the menu, reads a number,
    routes to a handler. running flag controls loop termination so we never use break/System.exit which make flow harder
    to follow. */
    public void run() {
        printBanner(); // welcome banner, printed once

        boolean running = true; // loop flag, flipped to false when user confirms exit
        while (running) {
            printMainMenu(); // re-print menu every iteration so user always sees options after an action
            int choice = input.readInt("Select an option: "); // returns -1 on non-numeric input

            // route to the right handler, default catches invalid choices including the -1 sentinel
            switch (choice) {
                case 1:
                    listAllCreatures(); // GET /api/creatures
                    break;
                case 2:
                    viewCreatureById(); // GET /api/creatures/{id}
                    break;
                case 3:
                    registerNewCreature(); // POST /api/creatures
                    break;
                case 4:
                    renameCreature(); // PUT /api/creatures/{id}/name with confirm
                    break;
                case 5:
                    removeCreature(); // DELETE /api/creatures/{id} with confirm
                    break;
                case 6:
                    viewCreatureObservations(); // GET /api/creatures/{id}/observations
                    break;
                case 7:
                    findFeedingsByTime(); // GET /api/feedings?time=HH:MM
                    break;
                case 8:
                    viewAllSystemUsers(); // GET /api/admin/users
                    break;
                case 0:
                    // exit with confirmation, capstone spec requires the prompt
                    if (input.readYesNo("Are you sure you want to exit?")) {
                        System.out.println();
                        System.out.println("Exiting Neon Ark CLI. Goodbye.");
                        running = false; // flip flag, loop ends after this iteration
                    }
                    break;
                default:
                    System.out.println();
                    System.out.println("'" + choice + "' is not a valid option. Choose 0-8.");
            }
        }
    }

    // ---------- menu printing ----------

    /* Prints the welcome banner once at program start. Separate from printMainMenu so it doesnt re-print every loop. */
    private void printBanner() {
        System.out.println("=====================================");
        System.out.println("       NEON ARK CLI SYSTEM");
        System.out.println("=====================================");
    }

    /* Prints the menu options. Order and labels match the capstone instructions exactly. Numbers used by the user
    match the case labels in run(). */
    private void printMainMenu() {
        System.out.println();
        System.out.println("1. List all creatures");
        System.out.println("2. View creature by ID");
        System.out.println("3. Register new creature");
        System.out.println("4. Rename creature");
        System.out.println("5. Remove creature");
        System.out.println("6. View creature observations");
        System.out.println("7. Find creatures by feeding time");
        System.out.println();
        System.out.println("--- Admin Only ---");
        System.out.println("8. View all system users");
        System.out.println();
        System.out.println("0. Exit");
        System.out.println("-----------------------------------------------------------");
    }

    // ---------- option 1: list all creatures ----------

    /* GET /api/creatures. Prints a table with key fields. REMOVED creatures are hidden by the backend, so this list is
    operational-only. */
    private void listAllCreatures() {
        System.out.println();
        System.out.println("--- All Active Creatures ---");
        try {
            // make the HTTP call through the service
            List<Creature> creatures = creatureService.listAllCreatures();

            // build the table rows from the creature list
            List<String> headers = List.of("ID", "Name", "Species", "Danger", "Condition", "Status", "Habitat");
            List<List<String>> rows = new ArrayList<>(); // mutable list since we build it row by row
            for (Creature c : creatures) {
                // each row is a list of strings matching the header order
                rows.add(List.of(
                        String.valueOf(c.getId()), // primitive long-to-string
                        nullSafe(c.getName()), // any field could in theory be null, defend against it
                        nullSafe(c.getSpecies()),
                        nullSafe(c.getDangerLevel()),
                        nullSafe(c.getCondition()),
                        nullSafe(c.getStatus()),
                        nullSafe(c.getHabitatName())
                ));
            }

            // hand off to the formatter to align columns and print
            TableFormatter.print(headers, rows);
        } catch (RuntimeException ex) {
            // any network or server error surfaces with the backends message included
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 2: view creature by id ----------

    /* GET /api/creatures/{id}. Prints the single creature in detail-style key-value lines. 404 surfaces as a friendly
    not-found message. */
    private void viewCreatureById() {
        System.out.println();
        System.out.println("--- View Creature by ID ---");
        Long id = readIdPrompt("Enter creature ID: "); // null if user typed non-numeric
        if (id == null) return; // bail, message already shown by helper

        try {
            Creature c = creatureService.getCreature(id);
            // detail layout, one field per line, easier to scan than a one-row table for a single record
            System.out.println();
            System.out.println("ID:           " + c.getId());
            System.out.println("Name:         " + nullSafe(c.getName()));
            System.out.println("Species:      " + nullSafe(c.getSpecies()));
            System.out.println("Danger Level: " + nullSafe(c.getDangerLevel()));
            System.out.println("Condition:    " + nullSafe(c.getCondition()));
            System.out.println("Status:       " + nullSafe(c.getStatus()));
            System.out.println("Habitat:      " + nullSafe(c.getHabitatName()) + " (id " + c.getHabitatId() + ")");
            System.out.println("Notes:        " + nullSafe(c.getNotes()));
            System.out.println("Created:      " + (c.getCreatedAt() == null ? "" : c.getCreatedAt().toString()));
        } catch (IllegalArgumentException ex) {
            // 404 path, backend says no creature with that id
            System.out.println("Not found: " + ex.getMessage());
        } catch (RuntimeException ex) {
            // any other failure, network or unexpected server error
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 3: register new creature ----------

    /* POST /api/creatures. Walks the user through the required fields, sends the request, prints the saved creature. */
    private void registerNewCreature() {
        System.out.println();
        System.out.println("--- Register New Creature ---");

        // collect each field with a prompt, no validation here since the backend validates and returns 400 on issues
        String name = input.readLine("Name: ");
        String species = input.readLine("Species: ");
        String dangerLevel = input.readLine("Danger level (LOW/MEDIUM/HIGH): ");
        String condition = input.readLine("Condition (STABLE/QUARANTINED/CRITICAL): ");
        String notes = input.readLine("Notes (optional): ");
        Long habitatId = readIdPrompt("Habitat ID: "); // null on non-numeric
        if (habitatId == null) return;

        try {
            // send to backend, get back saved creature with assigned id
            Creature saved = creatureService.registerCreature(name, species, dangerLevel, condition, notes, habitatId);
            System.out.println();
            System.out.println("Created: " + saved.getName() + " (id " + saved.getId() + ", status " + saved.getStatus() + ")");
        } catch (IllegalArgumentException ex) {
            // 404 on bad habitat id, or 400 on validation failure
            System.out.println("Invalid input: " + ex.getMessage());
        } catch (RuntimeException ex) {
            // other failures like network or 500
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 4: rename creature ----------

    /* PUT /api/creatures/{id}/name. Confirms before sending. 409 on duplicate name in habitat. */
    private void renameCreature() {
        System.out.println();
        System.out.println("--- Rename Creature ---");
        Long id = readIdPrompt("Enter creature ID: ");
        if (id == null) return;

        String newName = input.readLine("New name: "); // backend validates non-blank
        // confirmation prompt per capstone spec
        if (!input.readYesNo("Rename creature " + id + " to '" + newName + "'?")) {
            System.out.println("Cancelled."); // user said no, nothing sent
            return;
        }

        try {
            // service returns a Map since the response shape is one-off
            Object response = creatureService.renameCreature(id, newName);
            Map<?, ?> map = (Map<?, ?>) response; // safe cast, our API layer always returns a Map for this method
            // pull the display fields out by key
            System.out.println();
            System.out.println("Renamed: '" + map.get("oldName") + "' -> '" + map.get("newName") + "' (habitat: " + map.get("habitatName") + ")");
        } catch (IllegalArgumentException ex) {
            // 404 path
            System.out.println("Not found: " + ex.getMessage());
        } catch (ConflictException ex) {
            // 409, duplicate name in habitat
            System.out.println("Conflict: " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 5: remove creature ----------

    /* DELETE /api/creatures/{id}. Confirms before sending. Soft delete, the creature stays in the DB with status=REMOVED. */
    private void removeCreature() {
        System.out.println();
        System.out.println("--- Remove Creature ---");
        Long id = readIdPrompt("Enter creature ID: ");
        if (id == null) return;

        // confirmation prompt per capstone spec, even more important here than rename since deletes feel scarier
        if (!input.readYesNo("Remove creature " + id + "? This soft-deletes (status -> REMOVED).")) {
            System.out.println("Cancelled.");
            return;
        }

        try {
            Creature removed = creatureService.removeCreature(id);
            System.out.println();
            System.out.println("Removed: " + removed.getName() + " (id " + removed.getId() + ", status now " + removed.getStatus() + ")");
        } catch (IllegalArgumentException ex) {
            System.out.println("Not found: " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 6: view creature observations ----------

    /* GET /api/creatures/{id}/observations. Prints the creature header info, then a table of observations. Empty
    observations list is a valid state and gets a "no rows" placeholder from the table formatter. */
    @SuppressWarnings("unchecked")
    private void viewCreatureObservations() {
        System.out.println();
        System.out.println("--- View Creature Observations ---");
        Long id = readIdPrompt("Enter creature ID: ");
        if (id == null) return;

        try {
            // backend returns a nested map: creature fields plus observations array
            Object response = creatureService.getCreatureWithObservations(id);
            Map<String, Object> map = (Map<String, Object>) response;

            // print the creature header info above the table
            System.out.println();
            System.out.println("Creature: " + map.get("name") + " (id " + map.get("id") + ")");
            System.out.println("Species:  " + map.get("species"));
            System.out.println("Status:   " + map.get("status"));
            System.out.println("Habitat:  " + map.get("habitatName"));
            System.out.println();
            System.out.println("Observations (newest first):");

            // pull out the observations list, Jackson gives us List<Map<String,Object>>
            List<Map<String, Object>> observations = (List<Map<String, Object>>) map.get("observations");

            // build rows from each observation map, fields accessed by string key
            List<String> headers = List.of("ID", "When", "Author", "Note");
            List<List<String>> rows = new ArrayList<>();
            if (observations != null) {
                for (Map<String, Object> obs : observations) {
                    rows.add(List.of(
                            String.valueOf(obs.get("id")),
                            String.valueOf(obs.get("observedAt")),
                            String.valueOf(obs.get("authorFullName")),
                            String.valueOf(obs.get("note"))
                    ));
                }
            }
            TableFormatter.print(headers, rows);
        } catch (IllegalArgumentException ex) {
            System.out.println("Not found: " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 7: find creatures by feeding time ----------

    /* GET /api/feedings?time=HH:MM. Backend validates the time format and returns 400 on malformed input. Empty list
    is a valid state if no creatures are scheduled at that time. */
    private void findFeedingsByTime() {
        System.out.println();
        System.out.println("--- Find Creatures by Feeding Time ---");
        String time = input.readLine("Time (HH:MM): ");

        try {
            // service forwards to the API, throws IllegalArgumentException on 400
            List<FeedingResponse> feedings = feedingService.findFeedingsAt(time);

            // print a heading so the user knows what time they searched
            System.out.println();
            System.out.println("Feedings at " + time + ":");

            // build table from the feeding rows
            List<String> headers = List.of("Feeding ID", "Creature ID", "Creature", "Habitat", "Feed Time");
            List<List<String>> rows = new ArrayList<>();
            for (FeedingResponse f : feedings) {
                rows.add(List.of(
                        String.valueOf(f.getFeedingId()),
                        String.valueOf(f.getCreatureId()),
                        nullSafe(f.getCreatureName()),
                        nullSafe(f.getHabitatName()),
                        f.getFeedTime() == null ? "" : f.getFeedTime().toString()
                ));
            }
            TableFormatter.print(headers, rows);
        } catch (IllegalArgumentException ex) {
            // 400 path, surface the backends specific message about format
            System.out.println("Invalid input: " + ex.getMessage());
        } catch (RuntimeException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- option 8: view all system users (admin) ----------

    /* GET /api/admin/users. Prints the full user list. No auth in this implementation, the backend always returns
    the full list. */
    private void viewAllSystemUsers() {
        System.out.println();
        System.out.println("--- All System Users ---");
        try {
            List<UserAdmin> users = adminUserService.listAllUsers();

            // build the table, joining roles list with a comma for the display column
            List<String> headers = List.of("ID", "Full Name", "Email", "Phone", "Username", "Roles");
            List<List<String>> rows = new ArrayList<>();
            for (UserAdmin u : users) {
                String rolesJoined = u.getRoles() == null ? "" : String.join(", ", u.getRoles()); // ["ADMIN","STAFF"] -> "ADMIN, STAFF"
                rows.add(List.of(
                        String.valueOf(u.getId()),
                        nullSafe(u.getFullName()),
                        nullSafe(u.getEmail()),
                        nullSafe(u.getPhone()),
                        nullSafe(u.getUsername()),
                        rolesJoined
                ));
            }
            TableFormatter.print(headers, rows);
        } catch (RuntimeException ex) {
            System.out.println("ERROR: " + ex.getMessage());
        }
    }

    // ---------- helpers ----------

    /* Prompts for a Long id, returns null and prints a friendly message on bad input. Used by every option that
    needs an id. Centralized so we dont repeat the validation in every flow. */
    private Long readIdPrompt(String prompt) {
        int raw = input.readInt(prompt); // returns -1 on non-numeric
        if (raw < 0) {
            System.out.println("Invalid ID, must be a positive number."); // friendly bail message
            return null;
        }
        return (long) raw; // promote to Long since our API expects Long ids
    }

    /* Returns the input string or empty string if null. Defends against null fields without cluttering display code
    with ternaries. */
    private String nullSafe(String s) {
        return s == null ? "" : s;
    }
}