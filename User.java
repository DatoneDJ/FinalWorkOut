import java.io.FileReader;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Vector;

public class User {
    private String username;
    private Vector<Workout> customWorkouts = new Vector<>();
    private Vector<Vector<Workout>> weekPlan = new Vector<>();
    private Vector<Vector<Object>> records = new Vector<>();
    private Workout[] workoutRecords;
    
    //------------------Constructors------------------
    
    public User() {
        username = "Placeholder";
    }
    
    public User(String username){
        this.username = username;
    }
    
    //------------------Setters------------------
    public void setUsername(String username){
        this.username = username;
    }
    
    //------------------Getters------------------
    public String getUsername(){
        return username;
    }
    
    public Workout getCustomWorkout(int index){
        return customWorkouts.get(index);
    }
    
    public Vector<Workout> getWeekPlan(int index){
        return weekPlan.get(index); // Note that it returns a vector of workouts, specifically the index of the day
    }
    
    //------------------Methods------------------
    public void addWorkout(String type, String name, String muscleGroup, double weight, int sets, int reps, int cardioTime, double distance){
        switch (type) {
            case "Strength": {
                StrengthWorkout custom = new StrengthWorkout(name,muscleGroup,weight,sets,reps);
                customWorkouts.add(custom);
                break;
            }
            case "Cardio": {
                CardioWorkout custom = new CardioWorkout(name,cardioTime,distance);
                customWorkouts.add(custom);
                break;
            }
        }
                
    }
    
    public void addToPlan(int day, int workoutIndex){ // Use day as index for the day of the week
        if (day > 6) {
            System.out.println("Error: One week has seven days.");
            return;
        }
        while (weekPlan.size() < 7){
            weekPlan.add(new Vector<Workout>());
        }
        if (workoutIndex < customWorkouts.size())
            {
                weekPlan.get(day).add(customWorkouts.get(workoutIndex));
            }
        else
            {
               System.out.println("Error: Invalid custom workout"); 
            }
    }
    
    public void resetPlan(){
        weekPlan.clear();
    }
    
    // Display methods
    public void displayUserInfo(){
        System.out.println(username);
    }
    
    public void displayCustomWorkouts(){
        for (Workout workout : customWorkouts){
           System.out.println(workout.getName());
        }
    }
    
    /*public void displayWorkoutRecords() {
        for (Workout workout : customWorkouts){
           System.out.println(workout.getName());
        }
    }*/
    
    public void writeUserRecords(){
        
        // Will try opening and catch if it can't open/make file
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(username + ".txt"));
            
            // Will first write user info
            writer.write("Username:\n" + username + "\n\nCustom Workouts:\n");
            
            
            for (Workout workout : customWorkouts){
                writer.write(workout.getName() + ",");

                // Checks if the workout is a strength or cardio workout, or neither

                if (workout instanceof StrengthWorkout strengthWorkout){
                    writer.write("Strength Workout,");
                    writer.write(strengthWorkout.getMuscleGroup() + ",");
                    writer.write(strengthWorkout.getWeight() + ",");
                    writer.write(strengthWorkout.getSets() + "," + strengthWorkout.getReps() + "\n");
                }
                else if (workout instanceof CardioWorkout cardioWorkout){
                    writer.write("Cardio Workout,");
                    writer.write(cardioWorkout.getCardioTime() + ",");
                    writer.write(cardioWorkout.getDistance() + "\n");
                } else {
                    writer.write("Generic Workout\n");
                }

                System.out.println(workout.getName() + " saved to records.");
            }
        writer.write("\nCurrent Weekly Plan:");
        
        int dayIndex = 0;
        for (Vector<Workout> day : weekPlan){
            
            writer.write("\nDay: " + ++dayIndex + "\n");
            
            if (!day.isEmpty())
                {
                    
                    for (int workoutIndex = 0; workoutIndex < day.size(); workoutIndex++)
                        {
                            writer.write(day.get(workoutIndex).getName() + ",");
                            
                            if (day.get(workoutIndex) instanceof StrengthWorkout strengthWorkout){
                                writer.write("Strength Workout,");
                                writer.write(strengthWorkout.getMuscleGroup() + ",");
                                writer.write(strengthWorkout.getWeight() + ",");
                                writer.write(strengthWorkout.getSets() + "," + strengthWorkout.getReps() + "\n");
                            }
                                else if (day.get(workoutIndex) instanceof CardioWorkout cardioWorkout){
                                writer.write("Cardio Workout,");
                                writer.write(cardioWorkout.getCardioTime() + ",");
                                writer.write(cardioWorkout.getDistance() + "\n");
                            } else {
                                writer.write("Generic Workout\n");
                            }
                        }
                }
            else
                {
                    writer.write("N/A\n");
                }
            
        }
        
        System.out.println("Weekly Plan saved to records.\n--------------");
        writer.close();
        } catch (IOException e) {
            System.out.println("Error writing to file.");
            //e.printStackTrace();
        }
    }
    
    public void readUserFile(){
        
        // Will try opening and catch if unable
        try {
            BufferedReader reader = new BufferedReader(new FileReader(username + ".txt"));
            int index = 0;
            Vector<Workout> readWorkouts = new Vector<>();
            Vector<Vector<Workout>> readPlan = new Vector<>();
            Vector<Vector<Object>> records = new Vector<>();
            
            // Will read file line by line
            String fileLine;
            reader.readLine();
            username = reader.readLine();
            reader.readLine(); reader.readLine();
            
            // Will add days to weekly plan vector
            for (int i = 0; i < 7; i++){
                readPlan.add(new Vector<Workout>());
            }
            
            // Will run through each custom workout until the weekly plan
            while(!(fileLine = reader.readLine()).equals("Current Weekly Plan:")){
                String[] lineSplit = fileLine.split(",");
                records.add(new Vector<>());
                
                for (int stringIndex = 0; stringIndex < lineSplit.length; stringIndex++) {
                    records.get(index).add(lineSplit[stringIndex]);
                }
                
                index++;
            }
            
            // Will add objects to the local custom workouts vector and pass them to the global custom workouts vector
            // System.out.println(records.size());       Checking for size of vector
            for (int objectIndex = 0; objectIndex < index - 1; objectIndex++){
                //System.out.println(objectIndex);
                if (records.get(objectIndex).get(1).equals("Strength Workout")){ // Will cast values to their intended type
                    readWorkouts.add(new StrengthWorkout(
                            (String) records.get(objectIndex).get(0),
                            (String) records.get(objectIndex).get(2),
                            Double.parseDouble((String) records.get(objectIndex).get(3)),
                            Integer.parseInt((String)records.get(objectIndex).get(4)),
                            Integer.parseInt((String)records.get(objectIndex).get(5))
                    ));
                } else if (records.get(objectIndex).get(1).equals("Cardio Workout")){
                    readWorkouts.add(new CardioWorkout(
                            (String) records.get(objectIndex).get(0),
                            Integer.parseInt((String)records.get(objectIndex).get(2)),
                            Double.parseDouble((String) records.get(objectIndex).get(3))
                    ));
                }
            }
            
            //System.out.println(readWorkouts.size());      Checking for size of vector
            customWorkouts = readWorkouts;
            
            
            // Will read the weekly plan
            int dayIndex = 1;
            while((fileLine = reader.readLine()) != null){
                if (fileLine.matches("Day: " + dayIndex)){
                    dayIndex++;
                    //System.out.println(dayIndex);
                }
                else if (fileLine.matches("N/A")){
                    //System.out.println("Hi");
                }
                else if (!fileLine.isBlank()){                    
                    String[] lineSplit = fileLine.split(",");
        
                    switch (lineSplit[1]) {
                        case "Strength Workout": {
                            //System.out.println("Strength");
                            readPlan.get(dayIndex - 1).add(new StrengthWorkout(lineSplit[0],lineSplit[2],Double.parseDouble(lineSplit[3]),Integer.parseInt(lineSplit[4]),Integer.parseInt(lineSplit[5])));
                            break;
                        }
                        case "Cardio Workout": {
                            //System.out.println("Cardio");
                            readPlan.get(dayIndex - 1).add(new CardioWorkout(lineSplit[0],Integer.parseInt(lineSplit[2]),Double.parseDouble(lineSplit[3])));
                            break;
                        }
                    }
                }
                
            }
            
            weekPlan = readPlan;
            
            
        reader.close();
        } catch (IOException e) {
            System.out.println("New user detected.");
            //e.printStackTrace();
        }
    }
    
    public void writeRecords(){
        
        Vector<String> readingRecords = new Vector<>();
        String fileLine;
        int weekNum = 1;
        
        try {            
            BufferedReader reader = new BufferedReader(new FileReader(username + "Records.txt"));
            reader.readLine();
            weekNum = Integer.parseInt(reader.readLine());
            weekNum++;
            reader.readLine();
            
            // Saving previous records
            while ((fileLine = reader.readLine()) != null){
                readingRecords.add(fileLine);
                
            }
            
            reader.close();
            
        } catch (IOException e) {
            //System.out.println("Error writing to file.");
            weekNum = 1;
        }
        
        try {
            int dayNum = 1;
            
            // Now Writing
            BufferedWriter writer = new BufferedWriter(new FileWriter(username + "Records.txt"));
            
            writer.write("------- Current Week -------\n" + (weekNum) + "\n----------------------------\n");
            
            for (String line : readingRecords){
                writer.write(line + "\n");
            }
            
                writer.write("\n---Week " + (weekNum) + "---\n");
                for (Vector<Workout> day : weekPlan){
                    writer.write("-Day: " + dayNum + "-\n");
                    for (Workout workout : day){
                        if (workout instanceof StrengthWorkout strengthWorkout){
                        writer.write(strengthWorkout.getName() + " | Strength | " + strengthWorkout.getMuscleGroup() + " workout | " + strengthWorkout.getWeight() + " weight | " + strengthWorkout.getSets() + " sets of " + strengthWorkout.getReps() + " reps |\n");
                    }
                        else if (workout instanceof CardioWorkout cardioWorkout){
                        writer.write(cardioWorkout.getName() + " | Cardio | " + cardioWorkout.getCardioTime() + " seconds | " + cardioWorkout.getDistance() + " distance |\n");
                        }
                    }
                    if (day.isEmpty()){
                        writer.write("N/A\n");
                    }
                    dayNum++;
                }
            
            for (Vector<Workout> day : weekPlan){
                for (Workout workout : day){
                    if (workout instanceof StrengthWorkout strengthWorkout){
                        writer.write(strengthWorkout.getName() + " | Strength | " + strengthWorkout.getMuscleGroup() + " workout | " + strengthWorkout.getWeight() + " weight | " + strengthWorkout.getSets() + " sets of " + strengthWorkout.getReps() + " reps |\n");
                    }
                    else if (workout instanceof CardioWorkout cardioWorkout){
                        writer.write(cardioWorkout.getName() + " | Cardio | " + cardioWorkout.getCardioTime() + " seconds | " + cardioWorkout.getDistance() + " distance |\n");
                    }
                }
            }
            
            System.out.println("Records recorded.\n--------------");
            writer.close();
        }
        catch (IOException e) {
            System.out.println("Error writing to file.");
        }
        
    }
    
    public void displayReceipts(){
        String fileLine;
        try {            
            BufferedReader reader = new BufferedReader(new FileReader(username + "Records.txt"));
            
            while ((fileLine = reader.readLine()) != null){
                System.out.println(fileLine);
            }
            
            reader.close();
            
            } catch (IOException e) {
            System.out.println("Error reading file.");
        }
            
    }
    
    // Write user to users list method
    public void writeUsersList() {
        Vector<String> readList = new Vector<>();
        String fileLine;
        try {
            BufferedReader reader = new BufferedReader(new FileReader("users.txt"));
            
            while ((fileLine = reader.readLine()) != null){
                if (!(fileLine.equals(username))){
                    readList.add(fileLine);
                }
            }
            
            reader.close();
        } catch (IOException e) {
            System.out.println("No user list found. creating new one.");
        }
        
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter("users.txt"));
            
            for (String line : readList){
                writer.write(line + "\n");
            }
            writer.write(username);
            
            System.out.println("User list recorded.\n--------------");
            writer.close();
        } catch (IOException e) {
            System.out.println("Error creating user list.");
        }
    }
    
}
