package application;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MovieCatalog {
	private HashEntry[] hashTable;
	private int tableSize;
	private int count;

	public MovieCatalog() {
		allocate(11);
	}

	public HashEntry[] getHashTable() {
		return hashTable;
	}

	public void setHashTable(HashEntry[] hashTable) {
		this.hashTable = hashTable;
	}

	private boolean isPrime(int n) {
		if (n <= 1)
			return false;
		for (int i = 2; i * i <= n; i++) {
			if (n % i == 0)
				return false;
		}
		return true;
	}

	private int nextPrime(int n) {
		while (!isPrime(n))
			n++;
		return n;
	}

	public void allocate(int size) {
		tableSize = nextPrime(size);
		hashTable = new HashEntry[tableSize];
		count = 0;
	}

	public void put(Movie movie) {
		int index = hashFunction(movie.getTitle());
		if (hashTable[index] == null) {
			hashTable[index] = new HashEntry(movie.getTitle(), new AVLTree());
		}
		hashTable[index].getAvlTree().insert(movie);
		count++;
		if (averageHeight() > 3) {
			resize();
		}
	}

	public Movie get(String title) {
		int index = hashFunction(title);
		if (hashTable[index] != null) {
			return hashTable[index].getAvlTree().search(title);
		}
		return null;
	}

	public void erase(String title) {
		int index = hashFunction(title);
		if (hashTable[index] != null) {
			hashTable[index].getAvlTree().delete(title);
			count--;
		}
	}

	private int hashFunction(String title) {
		int hash = 0;
		for (char c : title.toCharArray()) {
			hash = (27 * hash + c) % tableSize;
		}
		return hash;
	}

//	private int hashFunction(String title) {
//		int i = 0;
//		int hash = 0;
//		while (i != title.length()) {
//			hash = title.charAt(i++);
//		}
//		return hash % tableSize;
//	}

	private void resize() {
		HashEntry[] oldTable = hashTable;
		allocate(tableSize * 2);
		for (HashEntry entry : oldTable) {
			if (entry != null && entry.getAvlTree() != null) {
				for (Movie movie : entry.getAvlTree().getAllMovies()) {
					put(movie);
				}
			}
		}
	}

	private double averageHeight() {
		int h = 0;
		int treenum = 0;
		for (HashEntry entry : hashTable) {
			if (entry != null && entry.getAvlTree() != null && !entry.getAvlTree().isEmpty()) {
				h += entry.getAvlTree().height();
				treenum++;
			}
		}
		if (treenum == 0)
			return 0;
		else
			return (double) (h / treenum);
	}
	public void saveMoviesToFile() {
		try (PrintWriter writer = new PrintWriter("movies.txt")) {
			for (HashEntry entry : hashTable) {
				if (entry != null && entry.getAvlTree() != null) {
					for (Movie movie : entry.getAvlTree().getAllMovies()) {
						writer.println(movie.getTitle() + "," + movie.getDescription() + "," + movie.getReleaseYear()
								+ "," + movie.getRating());
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void fill(File file) throws IOException {
	    try (Scanner scanner = new Scanner(file)) {
	        while (scanner.hasNextLine()) {
	            String title = scanner.nextLine().replace("Title:", "").trim();
	            String description = scanner.nextLine().replace("Description:", "").trim();
	            String releaseYearLine = scanner.nextLine().replace("Release Year:", "").trim();
	            int releaseYear = Integer.parseInt(releaseYearLine);
	            String ratingLine = scanner.nextLine().replace("Rating:", "").trim();
	            double rating = Double.parseDouble(ratingLine); 
	            Movie movie = new Movie(title, description, releaseYear, rating);
	            put(movie);
	            if (scanner.hasNextLine()) {
	                scanner.nextLine();
	            }
	        }
	    }
	}

	public void deallocate() {
		if (hashTable != null) {
			for (HashEntry entry : hashTable) {
				if (entry != null && entry.getAvlTree() != null) {
					entry.getAvlTree().clear();
				}
			}
		}
		hashTable = null;
		count = 0;
		tableSize = 0;
	}

	public void update(String title, String newDescription, int newReleaseYear, double newRating) {
		Movie movie = get(title);
		if (movie != null) {
			movie.setDescription(newDescription);
			movie.setReleaseYear(newReleaseYear);
			movie.setRating(newRating);
		}
	}

	public List<Movie> searchMoviesByYear(int releaseYear) {
		List<Movie> result = new ArrayList<>();
		for (HashEntry entry : hashTable) {
			if (entry != null) {
				result.add(entry.getAvlTree().searchByYear(releaseYear));
			}
		}
		if (!result.isEmpty()) {
			System.out.println("Movies found for this year");
			result.forEach(System.out::println);
		} else {
			System.out.println("No movies found for this year ");
		}
		return result;

	}

	public List<Movie> getAllMovies() {
		List<Movie> movies = new ArrayList<>();
		for (HashEntry entry : hashTable) {
			if (entry != null && entry.getAvlTree() != null) {
				movies.addAll(entry.getAvlTree().getAllMovies());
			}
			
		}
		return movies;
	}

	public List<Movie> getAllMoviesSorted(boolean ascending) {
		List<Movie> movies = new ArrayList<>();

		for (HashEntry entry : hashTable) {
			if (entry != null && entry.getAvlTree() != null) {
				movies.addAll(entry.getAvlTree().getAllMovies());
			}
		}
		if (ascending) {
			movies.sort((m1, m2) -> m1.getTitle().compareTo(m2.getTitle()));
		} else {
			movies.sort((m1, m2) -> m2.getTitle().compareTo(m1.getTitle()));
		}
		return movies;
	}

	public List<Movie> printTopRankedMovies() {
		List<Movie> topMovies = new ArrayList<>();
		for (HashEntry entry : hashTable) {
			if (entry != null) {
				Movie topMovie = entry.getAvlTree().getMaxRatedMovie();
				if (topMovie != null) {
					topMovies.add(topMovie);
				}
			}
		}
		return topMovies;
	}

	public List<Movie> printLeastRankedMovies() {
		List<Movie> leastMovies = new ArrayList<>();
		for (HashEntry entry : hashTable) {
			if (entry != null) {
				Movie leastMovie = entry.getAvlTree().getMinRatedMovie();
				if (leastMovie != null) {
					leastMovies.add(leastMovie);
				}
			}
		}
		return leastMovies;
	}
}