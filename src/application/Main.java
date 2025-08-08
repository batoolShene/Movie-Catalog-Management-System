package application;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

	private MovieCatalog movieCatalog = new MovieCatalog();
	private TableView<Movie> tableView = new TableView<>();
	private ObservableList<Movie> movies = FXCollections.observableArrayList();
	private Stage primaryStage;
	private File file;
	private final int[] currentIndex = { 0 };
	Label avlHeightLabel = new Label("the avlTree height is: ");
	ComboBox<String> sortingOrderBox = new ComboBox<>();
	private Label showLabell = new Label();
	private Label showLabel = new Label();

	@Override
	public void start(Stage primaryStage) {
		this.primaryStage = primaryStage;
		primaryStage.setTitle("Movie Catalog");

		TabPane tabPane = new TabPane();
		tabPane.getTabs().addAll(FileTab(), MovieTab());

		BorderPane layout = new BorderPane(tabPane);
		Scene scene = new Scene(layout, 800, 600);

		primaryStage.setScene(scene);
		primaryStage.show();
	}

	private Tab FileTab() {
		Tab fileTab = new Tab("File");
		fileTab.setClosable(false);

		VBox layout = new VBox(20);
		layout.setAlignment(Pos.CENTER);

		Button fileButton = new Button("Open File");
		fileButton.setOnAction(e -> loadFiles());

		Button saveButton = new Button("Save to File");
		saveButton.setOnAction(e -> saveMoviesToFile());

		Button exitButton = new Button("Exit");
		exitButton.setOnAction(e -> primaryStage.close());

		layout.getChildren().addAll(fileButton, saveButton, exitButton);
		
		fileTab.setContent(layout);
		return fileTab;
	}

	private Tab MovieTab() {

		Tab movieTab = new Tab("Movie");
		movieTab.setClosable(false);

		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);

		VBox l = new VBox(10);
		l.setAlignment(Pos.CENTER);

		VBox l0 = new VBox(10);
		l0.setAlignment(Pos.CENTER);

		initializeTableView();

		sortingOrderBox.getItems().addAll("Ascending", "Descending");
		sortingOrderBox.setValue("Ascending");

		Button addButton = new Button("Add Movie");
		addButton.setOnAction(e -> addMovie());

		Button updateButton = new Button("Update Movie");
		updateButton.setOnAction(e -> updateMovie());

		Button deleteButton = new Button("Delete Movie");
		deleteButton.setOnAction(e -> deleteMovie());

		Button searchButton = new Button("Search Movie");
		searchButton.setOnAction(e -> searchMovie());

		Button searchyearButton = new Button("Search by year");
		searchyearButton.setOnAction(e -> searchbyyear());

		Button nextButton = new Button("Next");
		nextButton.setOnAction(e -> navigateNext());

		Button previousButton = new Button("Previous");
		previousButton.setOnAction(e -> navigatePrevious());

		Button printButton = new Button("Print Sorted");
		printButton.setOnAction(e -> printSortedMovies());

		Button printTopLeastButton = new Button("Print Top and Least Ranked Movies");
		printTopLeastButton.setOnAction(e -> printTopAndLeastRankedMovies());

		HBox navigationButtons = new HBox(10, previousButton, nextButton);
		navigationButtons.setAlignment(Pos.CENTER);

		l.getChildren().addAll(addButton, updateButton, deleteButton, searchButton, searchyearButton);
		l0.getChildren().addAll(sortingOrderBox, printButton, printTopLeastButton, navigationButtons);
		VBox vv = new VBox();
		
		vv.getChildren().addAll(showLabell, showLabel, avlHeightLabel);
		HBox h0 = new HBox(150);
		h0.getChildren().addAll(l, l0, vv);
		layout.getChildren().addAll(tableView, h0);
		movieTab.setContent(layout);
		return movieTab;
	}

	private void initializeTableView() {
		TableColumn<Movie, String> titleColumn = new TableColumn<>("Title");
		titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));

		TableColumn<Movie, String> descriptionColumn = new TableColumn<>("Description");
		descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));

		TableColumn<Movie, Integer> releaseYearColumn = new TableColumn<>("Release Year");
		releaseYearColumn.setCellValueFactory(new PropertyValueFactory<>("releaseYear"));

		TableColumn<Movie, Double> ratingColumn = new TableColumn<>("Rating");
		ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));

		tableView.getColumns().addAll(titleColumn, descriptionColumn, releaseYearColumn, ratingColumn);
		tableView.setItems(movies);
	}

	private void loadFiles() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select File");
		file = fileChooser.showOpenDialog(primaryStage);

		if (file != null) {
			try {
				movieCatalog.fill(file);
				refreshTableView();
			} catch (IOException e) {
				System.out.print("Error");
			}
		}
	}

	private void saveMoviesToFile() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Save Movies");
		File saveFile = fileChooser.showSaveDialog(primaryStage);
		if (saveFile != null) {
			try {
				movieCatalog.saveMoviesToFile();
			} catch (Exception e) {
				System.out.print("Error");
			}
		}
	}

	private void navigateNext() {
		if (movieCatalog.getHashTable() == null || movieCatalog.getHashTable().length == 0) {
			System.out.print("the table is empty");
			return;
		}

		currentIndex[0] = (currentIndex[0] + 1) % movieCatalog.getHashTable().length;
		printSortedMovie();
	}

	private void navigatePrevious() {
		if (movieCatalog.getHashTable() == null || movieCatalog.getHashTable().length == 0) {
			System.out.print("the table is empty");
			return;
		}

		currentIndex[0] = (currentIndex[0] - 1 + movieCatalog.getHashTable().length)
				% movieCatalog.getHashTable().length;
		printSortedMovie();
	}

	private void printSortedMovie() {
		movies.clear();
		String selectedOrder = sortingOrderBox.getValue();
		boolean ascending = selectedOrder.equals("Ascending");
		HashEntry entry = movieCatalog.getHashTable()[currentIndex[0]];

		if (entry != null && entry.getAvlTree() != null) {
			List<Movie> sortedMovies = entry.getAvlTree().getAllMoviesSorted(ascending);
			movies.addAll(sortedMovies);
			avlHeightLabel.setText("the avlTree height is: " + entry.getAvlTree().height());
		} else {
			avlHeightLabel.setText("No movies available");
			System.out.println("No movies found");
		}
		tableView.setItems(movies);
		tableView.refresh();
	}

	private void printSortedMovies() {
		movies.clear();
		String selectedOrder = sortingOrderBox.getValue();
		boolean ascending = selectedOrder.equals("Ascending");
		HashEntry entry = movieCatalog.getHashTable()[currentIndex[0]];

		if (entry != null && entry.getAvlTree() != null) {
			List<Movie> sortedMovies = movieCatalog.getAllMoviesSorted(ascending);
			movies.addAll(sortedMovies);
			avlHeightLabel.setText("the avlTree height is: " + entry.getAvlTree().height());
		} else {
			avlHeightLabel.setText("No movies available");
			System.out.println("No movies found");
		}
		tableView.setItems(movies);
		tableView.refresh();
	}

	private void printTopAndLeastRankedMovies() {
		List<Movie> topMovies = new ArrayList<>();
		List<Movie> leastMovies = new ArrayList<>();

		for (HashEntry entry : movieCatalog.getHashTable()) {
			if (entry != null && entry.getAvlTree() != null) {
				Movie topMovie = entry.getAvlTree().getMaxRatedMovie();
				Movie leastMovie = entry.getAvlTree().getMinRatedMovie();
				if (topMovie != null) {
					topMovies.add(topMovie);
				}
				if (leastMovie != null) {
					leastMovies.add(leastMovie);
				}
			}
		}
		StringBuilder topMoviesText = new StringBuilder("Top Ranked Movies:\n");

		for (Movie movie : topMovies) {
			topMoviesText.append(movie.getTitle()).append(" the Rating: ").append(movie.getRating()).append("\n");
		}
		StringBuilder leastMoviesText = new StringBuilder("Least Ranked Movies:\n");
		for (Movie movie : leastMovies) {
			leastMoviesText.append(movie.getTitle()).append("the Rating: ").append(movie.getRating()).append("\n");
		}
		showLabell.setText(topMoviesText.toString());
		showLabel.setText(leastMoviesText.toString());
	}

	private void refreshTableView() {
		movies.clear();

		for (HashEntry entry : movieCatalog.getHashTable()) {
			if (entry != null && entry.getAvlTree() != null) {
				movies.addAll(entry.getAvlTree().getAllMovies());
			}
		}

		tableView.refresh();
	}

	private void addMovie() {
		Stage dialog = new Stage();
		dialog.setTitle("Add Movie");

		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);

		TextField titleField = new TextField();
		titleField.setPromptText("Title");

		TextField descriptionField = new TextField();
		descriptionField.setPromptText("Description");

		TextField releaseYearField = new TextField();
		releaseYearField.setPromptText("Release Year");

		TextField ratingField = new TextField();
		ratingField.setPromptText("Rating (0.0 - 10.0)");

		Button addButton = new Button("Add");
		addButton.setOnAction(e -> {
			try {
				String title = titleField.getText();
				String description = descriptionField.getText();
				int releaseYear = Integer.parseInt(releaseYearField.getText());
				double rating = Double.parseDouble(ratingField.getText());

				Movie movie = new Movie(title, description, releaseYear, rating);
				movieCatalog.put(movie);
				movies.add(movie);
				dialog.close();
			} catch (Exception ex) {
				System.out.print("Invalid input");
			}
		});

		layout.getChildren().addAll(titleField, descriptionField, releaseYearField, ratingField, addButton);
		dialog.setScene(new Scene(layout, 300, 300));
		dialog.show();
	}

	private void updateMovie() {
		Stage dialog = new Stage();
		dialog.setTitle("Update Movie");

		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);

		TextField titleField = new TextField();
		titleField.setPromptText("Title");

		TextField descriptionField = new TextField();
		descriptionField.setPromptText("New Description");

		TextField releaseYearField = new TextField();
		releaseYearField.setPromptText("New Release Year");

		TextField ratingField = new TextField();
		ratingField.setPromptText("New Rating");

		Button updateButton = new Button("Update");
		updateButton.setOnAction(e -> {
			try {
				String title = titleField.getText();
				String newDescription = descriptionField.getText();
				int newReleaseYear = Integer.parseInt(releaseYearField.getText());
				double newRating = Double.parseDouble(ratingField.getText());

				movieCatalog.update(title, newDescription, newReleaseYear, newRating);
				refreshTableView();
				dialog.close();
			} catch (Exception ex) {
				System.out.print("error");
			}
		});

		layout.getChildren().addAll(titleField, descriptionField, releaseYearField, ratingField, updateButton);
		dialog.setScene(new Scene(layout, 300, 300));
		dialog.show();
	}

	private void deleteMovie() {
		Stage dialog = new Stage();
		dialog.setTitle("delete Movie");

		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);

		TextField titleField = new TextField();
		titleField.setPromptText("Title");

		Button deleteButton = new Button("Delete Movie");
		deleteButton.setOnAction(e -> {
			String title = titleField.getText();
			movieCatalog.erase(title);
			titleField.clear();
			refreshTableView();
		});
		layout.getChildren().addAll(titleField, deleteButton);
		dialog.setScene(new Scene(layout, 300, 300));
		dialog.show();
	}
	private void searchMovie() {
		Stage dialog = new Stage();
		dialog.setTitle("Search Movie");

		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);

		TextField searchField = new TextField();
		searchField.setPromptText("Title");

		Button searchButton = new Button("Search by title");
		searchButton.setOnAction(e -> {
			String title = searchField.getText();
			Movie movie = movieCatalog.get(title);
			tableView.getItems().clear();
			if (movie != null) {
				tableView.getItems().add(movie);
			}
			dialog.close();
		});
		layout.getChildren().addAll(searchField, searchButton);
		dialog.setScene(new Scene(layout, 300, 150));
		dialog.show();
	}

	private void searchbyyear() {
		Stage dialog = new Stage();
		dialog.setTitle("Search Movie");
		VBox layout = new VBox(10);
		layout.setAlignment(Pos.CENTER);
		TextField searchField = new TextField();
		searchField.setPromptText("Enter year");
		Button searchButton = new Button("Search by year");
		searchButton.setOnAction(e -> {
			try {
				int year = Integer.parseInt(searchField.getText().trim());
				List<Movie> movies = movieCatalog.searchMoviesByYear(year);
				tableView.getItems().clear();
				if (movies != null && !movies.isEmpty()) {
					tableView.getItems().addAll(movies);
				} else {
					System.out.println("No movies found");
				}

			} catch (NumberFormatException ex) {
				System.out.println("Invalid input");
			}
			dialog.close();
		});
		layout.getChildren().addAll(searchField, searchButton);
		dialog.setScene(new Scene(layout, 300, 150));
		dialog.show();
	}

	public static void main(String[] args) {
		launch(args);
	}
}
