package GameFolder.Map;

import GameFolder.GameObjects.Entities.AngryBomber;
import GameFolder.GameObjects.Entities.EnergyTower;
import GameFolder.GameObjects.Entities.Player;
import GameFolder.GameObjects.GameObject;
import GameFolder.GameObjects.PowerUps.AlarmClock;
import GameFolder.GameObjects.PowerUps.EnergyShard;
import GameFolder.GameObjects.PowerUps.Healer;
import GameFolder.GameObjects.PowerUps.TimeBuffer;
import GameFolder.GameObjects.Terrain.Text;
import GameFolder.GameObjects.Terrain.Wall;
import GameFolder.Resources.Location;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Stream;

/**
 * This class is simply here to connect and store all the rooms, nothing too fancy here
 */
public class Map {
    // Line used to test all the rooms
    //Player player = new Player(3, 8);

    Player player = new Player(6, 13);
    public Room curreentRoom;
    public Room roomTimerStart;

    // Rooms
    public ArrayList<Room> rooms = new ArrayList<>();

    // Used to purely convert rows and cols into x and y
    private Location locationConverter = new Location(0, 0);
    
    public Map(){
        for (int i = 0; i < 32; i++){
            rooms.add(new Room(player));
        }

        // Connecting every single room (I made a map that I followed with the map layout (Located at GameFolder/Resources/A Poorly Drawn Map Layout.png), but important to note that
        // the rooms in the map starts at num 0, so all the rooms are off by one.)
        rooms.get(0).setRoomAbove(rooms.get(1));

        rooms.get(1).setRoomBelow(rooms.get(0));
        rooms.get(1).setRoomOnLeft(rooms.get(2));

        rooms.get(2).setRoomOnRight(rooms.get(1));
        rooms.get(2).setRoomOnLeft(rooms.get(3));

        rooms.get(3).setRoomOnRight(rooms.get(2));
        rooms.get(3).setRoomAbove(rooms.get(4));

        rooms.get(4).setRoomBelow(rooms.get(3));
        rooms.get(4).setRoomOnRight(rooms.get(5));

        rooms.get(5).setRoomOnLeft(rooms.get(4));
        rooms.get(5).setRoomAbove(rooms.get(6));

        rooms.get(6).setRoomBelow(rooms.get(5));
        rooms.get(6).setRoomAbove(rooms.get(7));

        rooms.get(7).setRoomBelow(rooms.get(6));
        rooms.get(7).setRoomAbove(rooms.get(8));
        rooms.get(7).setRoomOnLeft(rooms.get(11));

        rooms.get(8).setRoomBelow(rooms.get(7));
        rooms.get(8).setRoomAbove(rooms.get(9));

        rooms.get(9).setRoomBelow(rooms.get(8));
        rooms.get(9).setRoomAbove(rooms.get(10));

        rooms.get(10).setRoomBelow(rooms.get(9));

        rooms.get(11).setRoomOnRight(rooms.get(7));
        rooms.get(11).setRoomOnLeft(rooms.get(12));

        rooms.get(12).setRoomOnRight(rooms.get(11));
        rooms.get(12).setRoomAbove(rooms.get(13));
        rooms.get(12).setRoomOnLeft(rooms.get(15));

        rooms.get(13).setRoomBelow(rooms.get(12));
        rooms.get(13).setRoomAbove(rooms.get(14));

        rooms.get(14).setRoomBelow(rooms.get(13));

        rooms.get(15).setRoomOnRight(rooms.get(12));
        rooms.get(15).setRoomOnLeft(rooms.get(16));

        rooms.get(16).setRoomOnRight(rooms.get(15));
        rooms.get(16).setRoomBelow(rooms.get(17));
        rooms.get(16).setRoomAbove(rooms.get(19));
        rooms.get(16).setRoomOnLeft(rooms.get(27));

        rooms.get(17).setRoomAbove(rooms.get(16));
        rooms.get(17).setRoomBelow(rooms.get(18));

        rooms.get(18).setRoomAbove(rooms.get(17));

        rooms.get(19).setRoomBelow(rooms.get(16));
        rooms.get(19).setRoomAbove(rooms.get(20));

        rooms.get(20).setRoomBelow(rooms.get(19));
        rooms.get(20).setRoomOnLeft(rooms.get(21));

        rooms.get(21).setRoomOnRight(rooms.get(20));
        rooms.get(21).setRoomOnLeft(rooms.get(22));

        rooms.get(22).setRoomOnRight(rooms.get(21));
        rooms.get(22).setRoomOnLeft(rooms.get(23));

        rooms.get(23).setRoomOnRight(rooms.get(22));
        rooms.get(23).setRoomBelow(rooms.get(24));

        rooms.get(24).setRoomAbove(rooms.get(23));
        rooms.get(24).setRoomOnRight(rooms.get(25));
        rooms.get(24).setRoomBelow(rooms.get(29));

        rooms.get(25).setRoomOnLeft(rooms.get(24));
        rooms.get(25).setRoomOnRight(rooms.get(26));

        rooms.get(26).setRoomOnLeft(rooms.get(25));

        rooms.get(27).setRoomOnRight(rooms.get(16));
        rooms.get(27).setRoomOnLeft(rooms.get(28));

        rooms.get(28).setRoomOnRight(rooms.get(27));
        rooms.get(28).setRoomOnLeft(rooms.get(29));

        rooms.get(29).setRoomAbove(rooms.get(24));
        rooms.get(29).setRoomOnRight(rooms.get(28));
        rooms.get(29).setRoomOnLeft(rooms.get(30));

        rooms.get(30).setRoomOnRight(rooms.get(29));
        rooms.get(30).setRoomOnLeft(rooms.get(31));

        rooms.get(31).setRoomOnRight(rooms.get(30));

        // Adding walls for each room

        // Reading the files from the resources
        for (int roomNum = 0; roomNum < 32; roomNum++){
            String roomFileName = "src/GameFolder/Resources/Rooms/room" + (roomNum + 1) + ".txt";
            String[][] roomLayout = new String[9][16];

            // Learned from https://www.digitalocean.com/community/tutorials/java-read-file-line-by-line
            try {
                // Debugging
                //System.out.println("line ran");

                BufferedReader reader = new BufferedReader(new FileReader(roomFileName));

                // Get the first line separately for the while loop
                String nextLine = reader.readLine();

                // Debugging
                //System.out.println("line 2 ran");

                int currentLine = 0;
                while (nextLine != null) {
                    // Debugging
                    //System.out.println(nextLine);

                    roomLayout[currentLine] = nextLine.split(" ");
                    currentLine++;

                    // Get the next line, split it
                    nextLine = reader.readLine();
                }

                reader.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Go through every element to check for walls
            for (int row = 0; row < 9; row++){
                for (int col = 0; col < 16; col++){
                    if (roomLayout[row][col].equals("w")){
                        rooms.get(roomNum).addObject(new Wall(col, row));
                    }
                }
            }
        }

        // Adding Texts to rooms
        rooms.get(0).addObject(new Text(3, 1, "Welcome to Weird Adventure"));
        rooms.get(0).addObject(new Text(3, 2, "Tab to toogle LDM (Low Detail Mode)"));
        rooms.get(0).addObject(new Text(7, 6, "Where you race to turn off the alarm clock before it went off,", 50, 0));
        rooms.get(0).addObject(new Text(7, 7, "after you forgot to turn it off when you woke up early.", 50, 0));
        rooms.get(0).addObject(new Text(11, 1, "WASD to Move"));
        rooms.get(0).addObject(new Text(11, 2, "Press Escape in this room to skip the introduction rooms"));
        rooms.get(1).addObject(new Text(5, 3, "Unfortunately the budget for this game is $0, so I cannot afford any sound"));
        rooms.get(2).addObject(new Text(7, 3, "Which also explains the pixelated art all around you right now."));
        rooms.get(3).addObject(new Text(9, 3, "Also, do you see that timer at the top right corner?"));
        rooms.get(4).addObject(new Text(9, 3, "It hasn't started yet, you'll know when it starts"));
        rooms.get(5).addObject(new Text(7, 5, "Reach to the end before the timer hit zero"));
        rooms.get(6).addObject(new Text(8, 6, "There will be optional challenges", -50, 0));
        rooms.get(6).addObject(new Text(8, 7, "if you need an extra minute.", -50, 0));
        rooms.get(6).addObject(new Text(8, 2, "The timer starts in the next room", -50, 0));
        rooms.get(6).addObject(new Text(8, 1, "Good Luck.", -50, 0));
        rooms.get(7).addObject(new Text(4, 4, "Left click to attack"));

        rooms.get(16).addObject(new Text(7, 5, "Press 2 to switch to energy bullets", 50, 0));
        rooms.get(16).addObject(new Text(7, 6, "Press 1 to switch back to regular bullets", 50, 0));

        // Adding PowerUps
        rooms.get(10).addObject(new TimeBuffer(7, 2));
        rooms.get(10).addObject(new Healer(8, 2, true));

        rooms.get(12).addObject(new Healer(6, 3, true));
        rooms.get(12).addObject(new Healer(9, 3, true));
        rooms.get(12).addObject(new Healer(6, 5, false));
        rooms.get(12).addObject(new Healer(9, 5, false));

        rooms.get(14).addObject(new Healer(1, 1, true));
        rooms.get(14).addObject(new Healer(1, 2, false));
        rooms.get(14).addObject(new Healer(2, 1, false));
        rooms.get(14).addObject(new Healer(14, 1, true));
        rooms.get(14).addObject(new Healer(14, 2, false));
        rooms.get(14).addObject(new Healer(13, 1, false));

        rooms.get(16).addObject(new EnergyShard(7, 4));
        rooms.get(16).addObject(new Healer(8, 4, true));

        rooms.get(18).addObject(new Healer(1, 7, true));
        rooms.get(18).addObject(new Healer(1, 6, false));
        rooms.get(18).addObject(new Healer(2, 7, false));
        rooms.get(18).addObject(new Healer(14, 6, false));
        rooms.get(18).addObject(new TimeBuffer(14, 7));
        rooms.get(18).addObject(new Healer(13, 7, false));

        rooms.get(20).addObject(new Healer(11, 2, true));
        rooms.get(20).addObject(new Healer(10, 2, false));
        rooms.get(20).addObject(new Healer(11, 3, false));

        rooms.get(23).addObject(new Healer(4, 2, true));

        rooms.get(26).addObject(new TimeBuffer(14, 4));
        rooms.get(26).addObject(new Healer(13, 4, false));
        rooms.get(26).addObject(new Healer(14, 3, false));
        rooms.get(26).addObject(new Healer(14, 5, false));

        rooms.get(29).addObject(new Healer(7, 4, true));
        rooms.get(29).addObject(new Healer(8, 4, true));

        rooms.get(31).addObject(new Healer(1, 1, true));
        rooms.get(31).addObject(new Healer(14, 1, true));
        rooms.get(31).addObject(new Healer(1, 7, true));
        rooms.get(31).addObject(new Healer(14, 7, true));
        rooms.get(31).addObject(new AlarmClock(1, 4));

        // Adding entities
        rooms.get(7).addObject(new EnergyTower(4, 1, player, false));

        rooms.get(10).addObject(new EnergyTower(4, 5, player, false));
        rooms.get(10).addObject(new EnergyTower(4, 10, player, false));

        rooms.get(14).addObject(new EnergyTower(2, 5, player, false));
        rooms.get(14).addObject(new EnergyTower(2, 10, player, false));
        rooms.get(14).addObject(new EnergyTower(6, 5, player, false));
        rooms.get(14).addObject(new EnergyTower(6, 10, player, false));

        rooms.get(18).addObject(new EnergyTower(5, 1, player, false));
        rooms.get(18).addObject(new EnergyTower(5, 3, player, false));
        rooms.get(18).addObject(new EnergyTower(7, 3, player, false));
        rooms.get(18).addObject(new EnergyTower(5, 14, player, false));
        rooms.get(18).addObject(new EnergyTower(5, 12, player, false));
        rooms.get(18).addObject(new EnergyTower(7, 12, player, false));

        rooms.get(20).addObject(new AngryBomber(3, 10, player, true));
        rooms.get(23).addObject(new EnergyTower(3, 5, player, true));
        rooms.get(23).addObject(new AngryBomber(2, 5, player, false));
        rooms.get(23).addObject(new AngryBomber(3, 4, player, false));
        rooms.get(24).addObject(new EnergyTower(4, 4, player, true));

        rooms.get(26).addObject(new EnergyTower(3, 13, player, false));
        rooms.get(26).addObject(new EnergyTower(5, 13, player, false));
        rooms.get(26).addObject(new EnergyTower(1, 5, player, false));
        rooms.get(26).addObject(new EnergyTower(7, 5, player, false));
        rooms.get(26).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(1, 7), locationConverter.convertRowColToLocation(7, 7))),false));
        rooms.get(26).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(7, 8), locationConverter.convertRowColToLocation(1, 8))),false));

        rooms.get(28).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(2, 3), locationConverter.convertRowColToLocation(2, 12))),true));
        rooms.get(28).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(6, 3), locationConverter.convertRowColToLocation(6, 12))),true));

        rooms.get(31).addObject(new EnergyTower(3, 1, player, false));
        rooms.get(31).addObject(new EnergyTower(4, 2, player, false));
        rooms.get(31).addObject(new EnergyTower(5, 1, player, false));
        rooms.get(31).addObject(new EnergyTower(1, 8, player, false));
        rooms.get(31).addObject(new EnergyTower(7, 8, player, false));
        rooms.get(31).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(1, 6), locationConverter.convertRowColToLocation(7, 6))),false));
        rooms.get(31).addObject(new AngryBomber(player, new ArrayList<>(Arrays.asList(locationConverter.convertRowColToLocation(7, 7), locationConverter.convertRowColToLocation(1, 7))),false));

        // Set current room and the room when the timer starts
        curreentRoom = rooms.get(0);
        roomTimerStart = rooms.get(7);

        // Testing
        /*
        rooms.get(0).addObject(new AngryBomber(2, 2, player, true));
        rooms.get(0).addObject(new EnergyTower(7, 2, player, false));
         */
    }

    public Room getCurrentRoom(){
        return curreentRoom;
    }
    public Player getPlayer() {
        return player;
    }
}
