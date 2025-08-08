package application;

public class Node {
	Movie movie;
	Node left, right;
	int height;

	public Node getLeft() {
		return left;
	}

	public void setLeft(Node left) {
		this.left = left;
	}

	public Node getRight() {
		return right;
	}

	public void setRight(Node right) {
		this.right = right;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	Node(Movie movie) {
		this.movie = movie;
		this.height = 1;
	}
}