package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible [] collectibles;      
	private int stored;       

	public NaiveInventory() {
		this.collectibles = new Collectible[INITIAL_CAPACITY];
		this.stored=0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (this.stored<this.collectibles.length){
			this.collectibles[this.stored] = collectible;
			this.stored++;
		} else{
			Collectible []new_col = new Collectible[this.collectibles.length*2];
			for (int i=0;i<this.collectibles.length;i++){
				new_col[i] = this.collectibles[i];
			} new_col[this.stored] = collectible;
			this.stored++;
			this.collectibles = new_col;
		}

	}

	@Override
	public float getTotalWeight() {
		float weight=0;
		for (int i=0;i<this.collectibles.length;i++){
			if (this.collectibles[i]!=null){
				weight+=this.collectibles[i].getWeight();
			}
		}
		return weight;
	}

	@Override
	public int getCurrentCount() {
		return this.stored;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return this.collectibles;
	}
}
