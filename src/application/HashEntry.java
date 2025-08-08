package application;

public class HashEntry {
	private String movieTitle;
	private AVLTree avlTree;
	public Movie m;
	
	public HashEntry(String movietitle) {
		this(movietitle, null);
	}

	public Movie getM() {
		return m;
	}

	public void setM(Movie m) {
		this.m = m;
	}

	public HashEntry(String movieTitle, AVLTree avlTree) {
		this.movieTitle = movieTitle;
		this.avlTree = avlTree;
	}

	public HashEntry(Movie m, AVLTree avlTree) {
		this.m = m;
		this.avlTree = avlTree;
	}

	public String getMovieTitle() {
		return movieTitle;
	}

	public void setDate(String movieTitle) {
		this.movieTitle = movieTitle;
	}

	public AVLTree getAvlTree() {
		return avlTree;
	}

	public void setAvlTree(AVLTree avlTree) {
		this.avlTree = avlTree;
	}

	@Override
	public String toString() {
		return "HashEntry{" + "Movietitle=" + movieTitle + " avlTree=" + avlTree + '}';
	}
}
