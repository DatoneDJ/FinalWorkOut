import java.util.InputMismatchException;
import java.util.Scanner;
import java.util.Vector;
import java.time.LocalDate;

public class  FitnessTracker{

    public static Scanner scanner = new Scanner(System.in);

    public static User currentUser;

            //calorie and meal tracking variables
            public static double calTotal = 0;
            public static double dailyCal = 0;
            public static Vector<String> meals = new Vector<String>(); 
            public static Vector<Double> mealCalories = new Vector<Double>(); 

 	public static void main(String[] args) {

    //user name input
        System.out.println("enter user name: ");
    String username = scanner.next();

currentUser = new User(username);

// Load previously saved workouts
currentUser.readUserFile();
currentUser.writeUsersList();

        //user oprion slection
        int option =  0;

        while (true){

            //name placeholder for user name
            System.out.println("Hello " + currentUser.getUsername() );

            //option menu
            System.out.println("1 workout: \n" +
            "2 plan: \n" +
            "3 calorie tracker: \n" +
            "4. records: \n" +
            "0 exit: ");

            option = input(0,3);

            switch (option){
                case 1:
                    workout();
                    break;
                case 2:
                    plan();
                    break;
                case 3:
                    calorieTracker();   
                    break;
                case 4:
                    currentUser.displayReceipts();
                case 0:
                    currentUser.writeRecords();
                    System.out.println("Goodbye");
                    System.exit(0);
            }
        }
    }
        //track workout or create a new one
        public static int workout(){
           while (true){
            System.out.println("Workout" + "\n" + "1 track workout: \n" + " 2 create new workout: \n" + "0 back: ");
            switch (input(0,2)){
                case 1:
                    trackWorkout();
                    break;
                case 2:
                    createWorkout(null, null, null, 0, 0, 0, 0, 0);
                    break;
                case 0:
                    System.out.println("Back");
                    return (0);
            }
            }
        }
    
        //tracker for calories
        public static double calorieTracker(){
            
            while (true){
                //prints the current meals and calories consumed
            System.out.println("Calorie Tracker");
            System.out.println("todays meals: " + meals.size());
            System.out.println("calories consumed: " + calTotal + " / " + dailyCal + " daily calories"); 
            System.out.println("1 calculate calories needed: \n" + "2 add new meal: \n" + "0 back: ");  
          
          
            switch (input(0,2)){
                //calculate daily calories needed
                case 1:
                    System.out.println("calculate calories ");
                    
                    dailyCal += calCalc();
                    System.out.println("you need " + dailyCal + " daily calories");
                    break;
               //add a new meal and its calories
                case 2:
                    System.out.println("enter a new meal");
                    meals.add(inputString());
                    System.out.println("enter calories for this meal");
                    mealCalories.add(inputDouble());
                    calTotal += mealCalories.lastElement();
                    break;
                //back to main menu
                case 0:
                    System.out.println("Back");
                    return (0);
            }
        }
        }//track workout
        public static void trackWorkout(){
            //get the index of the current day of the week (0-6)
            int todayIndex = LocalDate.now().getDayOfWeek().getValue() - 1;
           
            Vector<Workout> todaysPlan = new Vector<>();
            try {
                 todaysPlan = currentUser.getWeekPlan(todayIndex);
            } catch (Exception e) {
                System.out.println("no week plan found");
            }
          
            boolean plan = !todaysPlan.isEmpty();

            //display the planned workouts for today
            System.out.println("todays planed workout: ");
            for (Workout workout : todaysPlan) {
                workout.displayWorkout();
            }
           
            System.out.println("1. track todays workout: \n" + "2. track custom workout: \n" + "0 back: ");

            
        
            switch (input(0,2)){
                case 1:
                    if (plan) {
                      System.out.println("Tracking today's planned workout:");
                      for (Workout workout : todaysPlan) {
                          workout.displayWorkout();
                      }
                    } else {
                        System.out.println("No planned workout for today.");
                    }
                    break;
                case 2:
                    int count = customWorkoutCount();
                    if (count == 0) {
                        System.out.println("No custom workouts available. Please create a workout first.");
                        break;
                    }
                    currentUser.displayCustomWorkouts();
                    System.out.println("select workout to track: ");
                    currentUser.getCustomWorkout(input(0, count - 1)).displayWorkout();
                    break;
                case 0:
                    System.out.println("Back");
                    return;
            }
        
}
        //create a new workout
        public static void createWorkout(String type, String name, String muscleGroup, double weight, int sets, int reps, int cardioTime, double distance){
           
        System.out.println("enter workout name: ");
        name = inputString();
           System.out.println("1 strength workout: \n" + "2 cardio workout: \n" + "0 back: ");
           switch (input(0,2)){
            case 1:

                type = "Strength";
                System.out.println("enter muscle group: ");
                muscleGroup = inputString();
                System.out.println("enter weight: ");
                weight = inputDouble();
                System.out.println("enter sets: ");
                sets = input(0,1000);
                System.out.println("enter reps: ");
                reps = input(0,1000);   
                break;
            case 2:
                type = "Cardio";
                System.out.println("enter cardio time in seconds: ");
                cardioTime = input(0,1000);
                System.out.println("enter distance in miles: ");
                distance = inputDouble(); 
                System.out.println("enter weight: ");
                weight = inputDouble(); 
                break;
            case 0:
                System.out.println("Back");
                return;
              } 
           
            currentUser.addWorkout(type, name, muscleGroup, weight, sets, reps, cardioTime, distance);
            currentUser.writeUserRecords();
        }
        //workout planer
        public static void plan(){
            System.out.println("Plan");
            System.out.println("1. see current plan: \n" + "2. edit plan: \n" + "3. reset plan: \n" + "0 back: ");
            switch (input(0,3)){
                case 1:
                    System.out.println("Current plan: ");
                    for (int i = 0; i < 7; i++) {
                        System.out.println("Day " + (i + 1) + ":");
                        for (Workout workout : currentUser.getWeekPlan(i)) {
                            workout.displayWorkout();
                        }
                    }
                    break;
                case 2:
                    int count = customWorkoutCount();
                    System.out.println("Edit plan: ");
                    if (count == 0) {
                        System.out.println("No custom workouts available. Please create a workout first.");
                        break;
                    }
                    

                    System.out.println("enter day of the week (1-7): ");
                    int day = input(1,7);

                    System.out.println("select workout to add to plan: ");
                    currentUser.displayCustomWorkouts();

                    int workoutIndex = input(0, count - 1);


                    currentUser.addToPlan(day - 1, workoutIndex);
                    currentUser.writeUserRecords();
                    break;
                case 3:
                    System.out.println("reset plan: ");
                    currentUser.resetPlan();
                    currentUser.writeUserRecords();
                    break;    
                case 0:
                    System.out.println("Back");
                    return;
            }
        }
        //calorie calculator
        public static double calCalc(){
             double weight = 0;
             double height = 0;
                int age = 0;
            
            //weight unit option selection
           System.out.println("select weight unit: \n" + "1 kg: \n" + "2 lb: \n" + "0 exit: ");
            switch (input(0,2)){
                case 1:
                    System.out.println("enter weight in kg: ");
                    weight = inputDouble();
                    break;
                case 2:
                    System.out.println("enter weight in lb: ");
                    weight = inputDouble() / 2.205;
                    break;

                case 0:
                    System.out.println("exit calorie calculator");
                    return (0);
            }
                    //height unit option selection
                    System.out.println("select height unit: \n" + "1 cm: \n" + "2 ft: \n" + "0 exit: ");
                    switch (input(0,2)){
                         
                        case 1:
                            System.out.println("enter height in cm: ");
                            height = inputDouble();
                            break;
                        case 2:
                            System.out.println("enter height in ft: ");
                            height = inputDouble() * 30.48  ;
                            break;
                        case 0:
                           System.out.println("exit calorie calculator");
                    return (0);
                    }
                    //age input
                    System.out.println("1 enter age: \n" + "0 exit: ");
                    switch (input(0,1)){
                        case 1:
                            System.out.println("enter age: ");
                            age = input(0,120);
                            break;
                        case 0:
                           System.out.println("exit calorie calculator");
                    return (0);
                           
                    }
                    //gender selection
                    System.out.println("select gender: \n" + "1 man: \n" + "2 woman: \n" + "0 exit: ");
                    switch (input(0,2)){
                        case 1:
                            System.out.println("man: ");
                            return (10 * weight) + (6.25 * height) - (5 * age) + 5;
                            
                            
                        case 2:
                            System.out.println("woman: ");
                            return (10 * weight) + (6.25 * height) - (5 * age) - 161;
                        case 0:
                           System.out.println("exit calorie calculator");
                    return (0);
                            
                    }
                  
return 0;
            }
        
//count the number of custom workouts
            public static int customWorkoutCount() {
                int count = 0;
                try {
                    while (true) {
                        currentUser.getCustomWorkout(count);
                        count++;
                    }
                } catch (IndexOutOfBoundsException e) {
                    return count;
                }
            }

        //check for invalid option input
        public static int input (int min, int max){
          int input = 0;
          while (true){
            try {
                System.out.println("Enter a number: ");
                input = scanner.nextInt();
                if (input < min || input > max){
                    System.out.println("Invalid input please enter a number between " + min + " and " + max);
                }
                else {
                    break;
                }
                
            } catch (InputMismatchException e){
                System.out.println("Invalid input");
                scanner.nextLine();
            }
          }
       return input;
        }
        public static double inputDouble (){
            double input;
            while (true){
           try {
                System.out.println("Enter a number: ");
                return scanner.nextDouble();
            } catch (InputMismatchException e){
                System.out.println("Invalid input");
                scanner.nextLine();
                
            }
            }
        }
        public static String inputString() {
    scanner.nextLine(); // clear leftover newline
    System.out.print("Enter text: ");
    return scanner.nextLine().replace(","," ");
        }
}
  
        


