import java.util.ArrayList;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class BurgerOrderApp extends Application {

    private Burger currentBurger;
    private ComboBox<String> burgerBox;
    private ListView<Ingredient> currentList;
    private ListView<Ingredient> extraList;
    private TextField qtyField;
    private Label feedbackLabel;
    private TextArea summaryArea;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Burger Order Station");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        burgerBox = new ComboBox<>();
        burgerBox.getItems().addAll("Beef Burger", "Chicken Burger", "Fish Burger");
        burgerBox.setPromptText("Select Burger");

        HBox topPane = new HBox(10, title, burgerBox);
        topPane.setPadding(new Insets(10));

        currentList = new ListView<>();
        currentList.setPrefSize(260, 180);

        extraList = new ListView<>();
        extraList.setPrefSize(260, 180);
        extraList.getItems().addAll(
            new Ingredient("Cheese", 1.50, 110, "Dairy", false),
            new Ingredient("Lettuce", 0.80, 10, "Vegetable", false),
            new Ingredient("Tomato", 0.80, 15, "Vegetable", false),
            new Ingredient("Onion", 1.00, 35, "Vegetable", false),
            new Ingredient("Bacon", 2.50, 140, "Meat", false),
            new Ingredient("Egg", 1.80, 90, "Extra", false)
        );

        Button addBtn = new Button("<< Add");
        Button removeBtn = new Button("Remove >>");
        VBox btnBox = new VBox(10, addBtn, removeBtn);

        VBox leftBox = new VBox(5, new Label("Current Ingredients:"), currentList);
        VBox rightBox = new VBox(5, new Label("Available Ingredients:"), extraList);
        HBox centerPane = new HBox(10, leftBox, btnBox, rightBox);
        centerPane.setPadding(new Insets(10));

        qtyField = new TextField("1");
        qtyField.setPrefWidth(50);

        Button calcBtn = new Button("Calculate");
        Button clearBtn = new Button("Clear");
        HBox controlRow = new HBox(10, new Label("Quantity (1-5):"), qtyField, calcBtn, clearBtn);

        feedbackLabel = new Label("Please select a burger.");
        feedbackLabel.setTextFill(Color.BLUE);

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefHeight(140);

        VBox bottomPane = new VBox(10, controlRow, feedbackLabel, summaryArea);
        bottomPane.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(topPane);
        root.setCenter(centerPane);
        root.setBottom(bottomPane);

        burgerBox.setOnAction(e -> {
            String selected = burgerBox.getValue();
            if (selected != null) {
                currentBurger = createBurger(selected);
                refreshList();
                summaryArea.clear();
                setFeedback("Selected " + selected + ".", false);
            }
        });

        addBtn.setOnAction(e -> {
            if (currentBurger == null) {
                setFeedback("Select a burger first.", true);
                return;
            }
            Ingredient item = extraList.getSelectionModel().getSelectedItem();
            if (item == null) {
                setFeedback("Select an ingredient from the right list.", true);
                return;
            }
            if (currentBurger.addIngredient(item)) {
                refreshList();
                setFeedback("Added " + item.getName() + ".", false);
            } else {
                setFeedback(item.getName() + " is already added.", true);
            }
        });

        removeBtn.setOnAction(e -> {
            if (currentBurger == null) {
                setFeedback("Select a burger first.", true);
                return;
            }
            Ingredient item = currentList.getSelectionModel().getSelectedItem();
            if (item == null) {
                setFeedback("Select an ingredient from the left list.", true);
                return;
            }
            if (item.isRequired()) {
                setFeedback("Cannot remove required ingredient: " + item.getName(), true);
                return;
            }
            if (currentBurger.removeIngredient(item)) {
                refreshList();
                setFeedback("Removed " + item.getName() + ".", false);
            }
        });

        calcBtn.setOnAction(e -> {
            if (currentBurger == null) {
                setFeedback("Select a burger first.", true);
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText().trim());
            } catch (Exception ex) {
                setFeedback("Enter a valid number (1 to 5).", true);
                return;
            }
            if (qty < 1 || qty > 5) {
                setFeedback("Quantity must be between 1 and 5.", true);
                return;
            }
            double totalPrice = currentBurger.calculatePrice() * qty;
            int totalCalories = currentBurger.calculateCalories() * qty;
            String result = currentBurger.getInfo() + "-------------------------\n"
                    + "Quantity: " + qty + "\n"
                    + "Total Price: RM " + String.format("%.2f", totalPrice) + "\n"
                    + "Total Calories: " + totalCalories + " kcal";
            summaryArea.setText(result);
            setFeedback("Order calculated!", false);
        });

        clearBtn.setOnAction(e -> {
            currentBurger = null;
            burgerBox.setValue(null);
            currentList.getItems().clear();
            qtyField.setText("1");
            summaryArea.clear();
            setFeedback("Order cleared. Please select a burger.", false);
        });

        Scene scene = new Scene(root, 650, 480);
        stage.setTitle("Burger Order Station");
        stage.setScene(scene);
        stage.show();
    }

    public Burger createBurger(String type) {
        Burger burger = new Burger(type);
        burger.addIngredient(new Ingredient("Bun", 2.00, 150, "Bread", true));
        if (type.equals("Beef Burger")) {
            burger.addIngredient(new Ingredient("Beef Patty", 6.50, 280, "Meat", true));
        } else if (type.equals("Chicken Burger")) {
            burger.addIngredient(new Ingredient("Chicken Patty", 5.50, 220, "Meat", true));
        } else if (type.equals("Fish Burger")) {
            burger.addIngredient(new Ingredient("Fish Patty", 6.00, 200, "Seafood", true));
        }
        return burger;
    }

    private void refreshList() {
        currentList.getItems().setAll(currentBurger.getIngredients());
    }

    private void setFeedback(String message, boolean isError) {
        feedbackLabel.setText(message);
        feedbackLabel.setTextFill(isError ? Color.RED : Color.GREEN);
    }

    public static void main(String[] args) {
        launch(args);
    }
}

class Ingredient {
    private String name;
    private double price;
    private int calories;
    private String category;
    private boolean required;

    public Ingredient(String name, double price, int calories, String category, boolean required) {
        this.name = name;
        this.price = price;
        this.calories = calories;
        this.category = category;
        this.required = required;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getCalories() { return calories; }
    public String getCategory() { return category; }
    public boolean isRequired() { return required; }

    @Override
    public String toString() {
        String text = name + " (" + category + ") - RM " + String.format("%.2f", price) + " - " + calories + " kcal";
        if (required) {
            text = text + " [Required]";
        }
        return text;
    }
}

class Burger {
    private String name;
    private ArrayList<Ingredient> ingredients;

    public Burger(String name) {
        this.name = name;
        this.ingredients = new ArrayList<>();
    }

    public String getName() { return name; }
    public ArrayList<Ingredient> getIngredients() { return ingredients; }

    public boolean hasIngredient(Ingredient target) {
        for (int i = 0; i < ingredients.size(); i++) {
            if (ingredients.get(i).getName().equalsIgnoreCase(target.getName())) {
                return true;
            }
        }
        return false;
    }

    public boolean addIngredient(Ingredient ingredient) {
        if (ingredient == null || hasIngredient(ingredient)) {
            return false;
        }
        ingredients.add(ingredient);
        return true;
    }

    public boolean removeIngredient(Ingredient ingredient) {
        if (ingredient == null || ingredient.isRequired()) {
            return false;
        }
        for (int i = 0; i < ingredients.size(); i++) {
            if (ingredients.get(i).getName().equalsIgnoreCase(ingredient.getName())) {
                ingredients.remove(i);
                return true;
            }
        }
        return false;
    }

    public double calculatePrice() {
        double total = 0;
        for (int i = 0; i < ingredients.size(); i++) {
            total = total + ingredients.get(i).getPrice();
        }
        return total;
    }

    public int calculateCalories() {
        int total = 0;
        for (int i = 0; i < ingredients.size(); i++) {
        	total = total + ingredients.get(i).getCalories();
        }
        return total;
    }
    
    public String getInfo() {
    	String info = "Burger: " + name + "\nIngredients:\n";
    	for (int i = 0; i < ingredients.size(); i++) {
    		Ingredient item = ingredients.get(i);
    		info = info + "- " + item.getName();
    		if (item.isRequired()) {
    			info = info + " (Required)";
    		}
    		info = info + ": RM " + String.format("%.2f", item.getPrice()) + ", " + item.getCalories() + " kcal\n";
    	}
    	return info;
    }
}


