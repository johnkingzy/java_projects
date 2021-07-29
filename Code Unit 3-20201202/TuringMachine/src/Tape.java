package Turing_machine;

public class Tape {
	private Cell currentCell; //cell pointer
	//method that creates a blank tape with a single cell
	//has blank spaces
	public Tape() {
		Cell newCell = new Cell();
		newCell.content = ' ';
		newCell.prev = null;
		newCell.next = null;
		currentCell = newCell;
	}
	//current cell pointer
	public Cell getCurrentCell() {
		return currentCell;
	}
	//current cell content
	public char getContent() {
		return currentCell.content;
	}
	//ch is the character that should be set into current cell
	public void setContent(char ch) {
		currentCell.content = ch;
	}
	//moves current cell one position to the left along the tape
	public void moveLeft() {
		if (currentCell.prev == null) {
			Cell newCell = new Cell();
			newCell.content = ' ';
			newCell.prev = null;
			newCell.next = currentCell;
			currentCell.prev = newCell;
		}
		currentCell = currentCell.prev;
	}
	//moves current cell one position to the right along the tape
	public void moveRight() {
		if (currentCell.next == null) {
			Cell newCell = new Cell();
			newCell.content = ' ';
			newCell.next = null;
			newCell.prev = currentCell;
			currentCell.next = newCell;
		}
		currentCell = currentCell.next;
	}
	//returns a String made up of chars from the cells
	public String getTapeContents() {
		Cell pointer = currentCell;
		while (pointer.prev != null)
			pointer = pointer.prev;
		String stringContent = "";
		while (pointer != null) {
			stringContent += pointer.content;
			pointer = pointer.next;
		}
		//returns a copy of the string
		stringContent = stringContent.trim();
		return stringContent;
	}
}