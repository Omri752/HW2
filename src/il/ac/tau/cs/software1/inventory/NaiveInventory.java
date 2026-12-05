package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	// TODO: add the fields:
	//       - an array of Collectibles (it may be larger than the number of items actually stored)
	//       - an int that counts how many items are actually stored
	private Collectible[] items;
	private int count;

	public NaiveInventory() {
		// TODO: implement
		this.items = new Collectible[INITIAL_CAPACITY];
		this.count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		// TODO: implement
		int n = this.items.length;
		if (this.count == n){
			Collectible[] new_items = new Collectible[2*n];
			for(int i = 0; i < n; i++){
				new_items[i] = this.items[i];
			}
			this.items = new_items;
		}
		this.items[this.count] = collectible;
		this.count++;
	}

	@Override
	public float getTotalWeight() {
		// TODO: implement
		float totalWeight = 0.f;
		for(int i = 0; i < this.count; i++){
			totalWeight = totalWeight + this.items[i].getWeight();
		}
		return totalWeight;
	}

	@Override
	public int getCurrentCount() {
		// TODO: implement
		return this.count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		// TODO: implement
		return this.items;
	}
}
