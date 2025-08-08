package application;

import java.util.ArrayList;
import java.util.List;

public class AVLTree {

	private Node root;

	private int height(Node node) {
		return node == null ? 0 : node.height;
	}

	public int height() {
		return height(root);
	}

	private Node rotateRight(Node y) {
		Node x = y.left;
		Node T = x.right;
		x.right = y;
		y.left = T;
		y.height = Math.max(height(y.left), height(y.right)) + 1;
		x.height = Math.max(height(x.left), height(x.right)) + 1;
		return x;
	}

	private Node rotateLeft(Node x) {
		Node y = x.right;
		Node T = y.left;
		y.left = x;
		x.right = T;
		x.height = Math.max(height(x.left), height(x.right)) + 1;
		y.height = Math.max(height(y.left), height(y.right)) + 1;
		return y;
	}

	public void insert(Movie movie) {
		root = insert(root, movie);
	}

	private Node insert(Node node, Movie movie) {
		if (node == null)
			return new Node(movie);

		if (movie.getTitle().compareTo(node.movie.getTitle()) < 0) {
			node.left = insert(node.left, movie);
		} else if (movie.getTitle().compareTo(node.movie.getTitle()) > 0) {
			node.right = insert(node.right, movie);
		} else {
			return node;
		}

		node.height = Math.max(height(node.left), height(node.right)) + 1;

		int balance = height(node.left) - height(node.right);

		if (balance > 1 && movie.getTitle().compareTo(node.left.movie.getTitle()) < 0) {
			return rotateRight(node);
		}
		if (balance < -1 && movie.getTitle().compareTo(node.right.movie.getTitle()) > 0) {
			return rotateLeft(node);
		}
		if (balance > 1 && movie.getTitle().compareTo(node.left.movie.getTitle()) > 0) {
			node.left = rotateLeft(node.left);
			return rotateRight(node);
		}
		if (balance < -1 && movie.getTitle().compareTo(node.right.movie.getTitle()) < 0) {
			node.right = rotateRight(node.right);
			return rotateLeft(node);
		}

		return node;
	}

	public void delete(String title) {
		root = delete(root, title);
	}

	private Node delete(Node node, String title) {
		if (node == null)
			return null;

		if (title.compareTo(node.movie.getTitle()) < 0) {
			node.left = delete(node.left, title);
		} else if (title.compareTo(node.movie.getTitle()) > 0) {
			node.right = delete(node.right, title);
		} else {
			if (node.left == null || node.right == null) {
				node = (node.left != null) ? node.left : node.right;
			} else {
				Node minNode = findMin(node.right);
				node.movie = minNode.movie;
				node.right = delete(node.right, minNode.movie.getTitle());
			}
		}

		if (node == null)
			return null;

		node.height = Math.max(height(node.left), height(node.right)) + 1;

		int balance = height(node.left) - height(node.right);

		if (balance > 1 && height(node.left.left) >= height(node.left.right)) {
			return rotateRight(node);
		}
		if (balance > 1 && height(node.left.left) < height(node.left.right)) {
			node.left = rotateLeft(node.left);
			return rotateRight(node);
		}
		if (balance < -1 && height(node.right.right) >= height(node.right.left)) {
			return rotateLeft(node);
		}
		if (balance < -1 && height(node.right.right) < height(node.right.left)) {
			node.right = rotateRight(node.right);
			return rotateLeft(node);
		}

		return node;
	}

	private Node findMin(Node node) {
		while (node.left != null)
			node = node.left;
		return node;
	}

	public boolean isEmpty() {
		return root == null;
	}

	public void clear() {
		root = null;
	}

	public void inOrderTraversal() {
		inOrderTraversal(root);
	}

	public void inOrderTraversal(Node node) {
		if (node != null) {
			inOrderTraversal(node.left);
			System.out.println(node.movie);
			inOrderTraversal(node.right);
		}
	}

	public Movie search(String title) {
		return search(root, title);
	}

	private Movie search(Node node, String title) {
		if (node == null) {
			return null;
		}

		if (title.equals(node.movie.getTitle())) {
			return node.movie;
		} else if (title.compareTo(node.movie.getTitle()) < 0) {
			return search(node.left, title);
		} else {
			return search(node.right, title);
		}
	}

	public Movie searchByYear(int year) {
		return searchByYear(root, year);
	}

	private Movie searchByYear(Node node, int year) {
		if (node == null) {
			return null;
		}

		if (year == (node.movie.getReleaseYear())) {
			return node.movie;
		} else if (year < node.movie.getReleaseYear()) {
			return searchByYear(node.left, year);
		} else {
			return searchByYear(node.right, year);
		}
	}

	public List<Movie> getAllMovies() {
		List<Movie> movies = new ArrayList<>();
		inOrderTraversal(root, movies);
		return movies;
	}

	public List<Movie> getAllMoviesSorted(boolean ascending) {
		List<Movie> movies = new ArrayList<>();
		inOrderTraversal(root, movies);
		if (ascending) {
			movies.sort((m1, m2) -> m1.getTitle().compareTo(m2.getTitle()));
		} else {
			movies.sort((m1, m2) -> m2.getTitle().compareTo(m1.getTitle()));
		}

		return movies;
	}

	private void inOrderTraversal(Node node, List<Movie> movies) {
		if (node != null) {
			inOrderTraversal(node.left, movies);
			movies.add(node.movie);
			inOrderTraversal(node.right, movies);
		}
	}

	public Movie getMaxRatedMovie() {
		return getMaxRatedMovie(root);
	}

	private Movie getMaxRatedMovie(Node node) {
		if (node == null) {
			return null;
		}
		while (node.right != null) {
			node = node.right;
		}
		return node.movie;
	}

	public Movie getMinRatedMovie() {
		return getMinRatedMovie(root);
	}

	private Movie getMinRatedMovie(Node node) {
		if (node == null) {
			return null;
		}
		while (node.left != null) {
			node = node.left;
		}
		return node.movie;
	}
}