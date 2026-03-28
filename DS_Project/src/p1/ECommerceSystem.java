package p1;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;
import java.util.InputMismatchException;

class Product
{
	int ID, discount, price;
	String name;
	double rating;
	
	//method for initialising the variables
	public void details(int ID, String Name, int price, int discount, double rating)
	{
		this.ID = ID;
		this.name = Name;
		this.price = price;
		this.discount = discount;
		this.rating = rating;
	}
	
	public void display()
	{
		System.out.println("Product ID: "+this.ID);
		System.out.println("Product Name: "+this.name);
		System.out.println("Product Price: "+this.price);
		System.out.println("Product Discount: "+this.discount);
		System.out.println("Product Rating: "+this.rating);
		System.out.println("---------------------");
	}

	// Helper for writing to file
	@Override
	public String toString() {
		return "ID: " + ID + " | Name: " + name + " | Price: " + price + " | Rating: " + rating;
	}
}

class ProductLL
{
	ProductLL next, prv;
	Product product;
	
	//constructor with parameter product from class Product
	//used it for initialising the variables
	ProductLL(Product P)
	{
		this.product = P;
		next = null;
		prv = null;
	}
}	

//basic stack operations
class Stack
{
	String [] Stack = new String[50];
	int top = -1;
	
	boolean isEmpty()
	{
		if(top == -1)
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	void push(String a)
	{
		Stack[++top] = a;
	}
	String pop()
	{
		String x = Stack[top];
		Stack[top--] = null;
		return x;
	}
}

class Cart
{
	ProductLL head, tail, cnode, delnode, newnode;
	Stack undoStack = new Stack();
	Stack redoStack = new Stack();
	
	boolean isEmpty()
	{
		if(head == null)
		{
			return true;
		}
		else
		{
			return false;
		}
	}

	// --- NEW FILE HANDLING METHOD USING DIRECT FILEWRITER ---
	void updateCartFile() {
		try (FileWriter writer = new FileWriter("./cart_status.txt")) {
			writer.write("======= LIVE CART STATUS =======\n");
			if (isEmpty()) {
				writer.write("Cart is empty.\n");
			} else {
				ProductLL temp = head;
				while (temp != null) {
					writer.write(temp.product.toString());
					temp = temp.next;
				}
			}
			writer.write("================================\n");
			writer.flush();
		} catch (IOException e) {
			System.out.println("Error updating cart file: " + e.getMessage());
		}
	}

	//add end
	void addtoCart(Product P)
	{
		newnode = new ProductLL(P);
				
		if(isEmpty())
		{
			head = newnode;
			tail = newnode;
			newnode.prv = null;
			newnode.next = null;
		}
		else
		{
			tail.next = newnode;
			newnode.prv = tail;
			tail = newnode;
		}
		
		System.out.println("Product "+P.name+" added to cart successfully!!");
		undoStack.push("Add:"+P.name);
		updateCartFile(); // Update file after adding
	}

	void removefromCart(String name)
	{
		if(isEmpty())
		{
			System.out.println("Your cart is empty!");
			return;	
		}
		
		delnode = head;
		
		//traversing and checking whether the node data is same as the one that user entered
		while(delnode != null && (!delnode.product.name.equalsIgnoreCase(name)))
		{
			delnode = delnode.next;
		}
		//if product is not found in the cart
		if(delnode == null)
		{
			System.out.println("Product not found in cart!!");
			return;
		}
		
		//there is only one product in the cart and we are removing it from the cart
		if(delnode == head && delnode == tail)
		{
			head = null;
			tail = null;
		}
		//if product to be removed is the first product in the cart
		else if(delnode == head)
		{
			head = head.next;
			head.prv = null;
		}
		//if product to be removed is the last product in the cart
		else if(delnode == tail)
		{
			tail = tail.prv;
			tail.next = null;
		}
		//deleting the product if it is in the middle middle
		else
		{
			delnode.prv.next = delnode.next;
			delnode.next.prv = delnode.prv;
		}
		
		System.out.println("Product removed from cart successfully!");
		
		String productRemoved = delnode.product.name;
		undoStack.push("Remove:"+productRemoved);
		updateCartFile(); // Update file after removing
	}
	
	void undo()// storing actions to undo the products added or deleted from customers cart
	{
		if(undoStack.isEmpty())
		{
			System.out.println("No product to undo!");
			return;
		}
		
		//splitting the product "Name:Productname" at ':' and storing the type of product in type array and name of product in name array
		String action = undoStack.pop();
		String parts[] = action.split(":");
		String type = parts[0];
		String name = parts[1];
		
		if(type.equals("Add"))
		{
			int temp = undoStack.top; //storing the addition action in the undo stack
			removefromCart(name);
			undoStack.top = temp;
			System.out.println("Undo: removed "+name);
		}
		 else if(type.equals("Remove"))
		 {
			 Product P = new Product(); //Creating a new node and address to add it back
			 P.name = name;
			 newnode = new ProductLL(P);
			 if(isEmpty())
			 {
				 head = newnode;
				 tail = newnode;
			 }
			 else
			 {
				 tail.next = newnode;
				 newnode.prv = tail;
				 tail = newnode;
			 }
			 System.out.println("Restoring "+name+" to cart");
		 }
		redoStack.push(action);
		updateCartFile(); // Update file after undo
	}
	
	void redo() // stores undone actions performed
	{
		if(redoStack.isEmpty())
		{
			System.out.println("No product to redo!");
			return;
		}

		String action = redoStack.pop();
		String parts[] = action.split(":");
		String type = parts[0];
		String name = parts[1];

		if(type.equals("Add"))
		{
			Product P = new Product(); //Creating a new node and address to add it back
			P.name = name;
			newnode = new ProductLL(P);
			if(isEmpty())
			{
				head = tail = newnode;
			}
			else 
			{
				tail.next = newnode;
				newnode.prv = tail;
				tail = newnode;
			}
			System.out.println("Redo adding "+name);
		}
		else if(type.equals("Remove"))
		{
			int temp = undoStack.top; //storing the action in the undo stack
			removefromCart(name);
			undoStack.top = temp;
			System.out.println("Redo removing "+name);
		}

		undoStack.push(action);
		updateCartFile(); // Update file after redo
	}

	void displayCart()
	{	
		//checking if cart is empty or not
		if(isEmpty())
		{
			System.out.println("Cart is empty!");
			return;
		}
		else
		{
			cnode = head;
			System.out.println("------- CART ITEMS -------");
			while(cnode != null)
			{
				System.out.println("ID: "+cnode.product.ID+"   "+cnode.product.name+"        Rs. "+cnode.product.price);
				cnode = cnode.next;
			}
		}
	}
}

class RequestProduct
{
	String cname, pname, details;
	RequestProduct next;
	
	//initialising the variables in a parameterised constructor for the class RequestProduct
	RequestProduct(String cname, String pname, String details)
	{
		this.cname = cname;
		this.pname = pname;
		this.details = details;
		this.next = null;
	}
}

class queue
{
	RequestProduct newnode, cnode, delnode, front, rear;
	
	boolean isEmpty()
	{
		if(front == null && rear == null)
		{
			return true;
		}
		else
		{
			return false;
		}
	}
	
	void enqueue(String cname, String pname, String details)
	{
		newnode = new RequestProduct(cname, pname, details); //creating a new object 
		
		//adding a request to the queue
		if(isEmpty())
		{
			front = rear = newnode;
			newnode.next = null;
		}
		else
		{
			rear.next = newnode;
			rear = newnode;
			newnode.next = null;
		}
		System.out.println("Product for "+cname+" is added to the queue!!");
	}
	
	//removing a request from the queue
	void dequeue()
	{
		if(isEmpty())
		{
			System.out.println("No requests in queue");
		}
		else
		{
			delnode = front;
			if(front == rear)
			{
				rear = null;
			}
			front = delnode.next;
			delnode.next = null;
			delnode = null;
		}
	}
	void display()
	{
		if(isEmpty())
		{
			System.out.println("Queue is empty!!!");
		}
		else
		{
			cnode = front;
			while(cnode != null)
			{
				System.out.println("Customer: "+cnode.cname+"| Product: "+cnode.pname);
				cnode = cnode.next;
			}
		}
	}
}

class Sort
{
	//sorting product based on price using bubble sort and passing that product as a parameter
	void price(Product[] P)
	{
		for(int i=0; i < 9; i++)
		{
			for(int j=0; j < 9-i; j++)
			{
				if(P[j].price > P[j+1].price)
				{
					Product temp = P[j];
					P[j] = P[j+1];
					P[j+1] = temp;
				}
			}
		}
		System.out.println("Products sorted by Price: ");
		{
			for(int i=0; i < 10 ;i++)
			{
				P[i].display();
			}
		}
	}
	
	//sorting the products based on rating by using bubble sort and passing the products as parameter to the method
	void rating(Product[] p)
	{
		for(int i=0; i < 9 ;i++)
		{
			for(int j=0; j < 9-i; j++)
			{
				if(p[j].rating < p[j+1].rating)
				{
					Product temp = p[j];
					p[j] = p[j+1];
					p[j+1] = temp;
				}
			}
		}
		System.out.println("Products sorted by Rating: ");
		for(int i=0; i < 10; i++)
		{
			p[i].display();
		}
	}
}

public class ECommerceSystem {

	public static void main(String[] args) {
		
		Scanner SC=new Scanner(System.in);
		Product[] product = new Product[10];
		
		int[] ID = {1,2,3,4,5,6,7,8,9,10};
		String[] Name = {"Laptop" , "TV" , "Mobile Phone" , "HeadPhones", "Air conditioners", "Refrigerator" , "Washing Machine", "Microwave" ,"Sofa", "Dining Table"};
		int[] Price = {65000, 55000, 15000, 7000, 20000, 60000, 45000, 12000, 85000, 120000};
		int[] Discount = {25, 15, 30, 5, 45, 38, 40, 10, 35, 20};
		double[] Rating = {4.5, 4.9, 4.2, 3.8, 4.3, 4.8, 4.1, 4.5, 5, 4.7};
		
		for(int i=0; i<10; i++)
		{
			product[i] = new Product();
			product[i].details(ID[i], Name[i], Price[i], Discount[i], Rating[i]);
		}

		//Saving the product list using direct FileWriter
		try (FileWriter writer = new FileWriter("./products_list.txt")) {
			writer.write("--- PRODUCT LIST ---\n");
			for (Product p : product) {
				writer.write(p.toString());
				writer.write(System.lineSeparator());
			}
			writer.flush();
		} catch (IOException e) {
			System.out.println("Error saving initial product list: " + e.getMessage());
		}
		
		//creating objects for the classes
		Cart cart = new Cart();
		queue obj2 = new queue();
		Sort obj3 = new Sort();
		
		// Initializing the cart file at startup
		cart.updateCartFile();

		//displaying the list of items available to the customer
		System.out.println("---------- PRODUCTS ----------");
		for(int i=0; i < 10;i++)
		{
			product[i].display();
		}	
		
		String choice;
		do
		{			
			System.out.println("1. Add to cart\n2. Remove from cart\n3. Display Cart\n4. Undo\n5. Redo\n6. Place Order\n7. Delivery Status\n8. File Complaint\n9. View Queue\n10. Sort by Price\n11. Sort by Rating");
			System.out.println("Enter your option");
			
			int opt = 0;
			// EXCEPTION HANDLING for menu input
			try {
				opt = SC.nextInt();
				SC.nextLine(); // Clear buffer
			} catch (InputMismatchException e) {
				System.out.println("Invalid input! Please enter a number.");
				SC.nextLine(); // Clear the invalid input
				choice = "y";
				continue;
			}
			
			switch(opt)
			{
			case 1:
				//accepting product name from user and adding it in the cart if and only if the product entered by the user exists in the product list
				System.out.println("Enter product to add: ");
				String productname = SC.nextLine();
				boolean found = false;
				
				//verifying whether the product is available or not and then only adding that product to the cart
				for(int i=0; i<10; i++)
				{
					if(product[i].name.equalsIgnoreCase(productname))
					{
						cart.addtoCart(product[i]);
						found = true;
						break;
					}
				}
				if(!found)
				{
					System.out.println("Product not found in product list!!");
				}
				break;
			case 2:
				//accepting which product to remove from cart and removing it if it exists in the product list
				System.out.println("Enter product to delete");
				String delproduct = SC.nextLine();
				cart.removefromCart(delproduct);
				break;
			case 3:
				//displaying products in the cart
				cart.displayCart();
				break;
			case 4:
				cart.undo();
				break;
			case 5:
				cart.redo();
				break;
			case 6:
				//accepts input from user and adds this to the queue for processing the orders placed iff that product exists
				System.out.println("Enter Customer Name: ");
				String cname = SC.nextLine();
				System.out.println("Enter product name: ");
				String pname = SC.nextLine();
				boolean exists = false;
				for(int i=0; i < 10; i++)
				{
					if(product[i].name.equalsIgnoreCase(pname)) {
						exists = true;
						break;
					}
				}
				if(exists)
				{
					obj2.enqueue(cname, pname, "Order placed!!!");
				}
				else
				{
					System.out.println("Product doesn't exist!");
				}
				break;
			case 7:
				//if there are orders in the queue
				if(obj2.isEmpty())
				{
					System.out.println("No orders for processing!!");
				}
				else
				{
					obj2.display();
					System.out.println("Product Dispatched!!");
					
				}
				break;
			case 8:
				//accepting customer name, product and issue with product and displaying to the user
				System.out.println("Enter Customer Name: ");
				String customer = SC.nextLine();
				System.out.println("Enter product name: ");
				String pn = SC.nextLine();
				System.out.println("Enter issue with product: ");
				String issue = SC.nextLine();
				System.out.println(customer+" faced issue \""+issue+"\" with the product "+pn);
				break;
			case 9:
				obj2.display();
				break;
			case 10:
				//displaying the products sorted by price
				obj3.price(product);
				break;
			case 11:
				//displaying objects sorted by rating
				obj3.rating(product);
				break;
			}
			System.out.println("Enter Y/y to continue");
			choice = SC.next();
		}
		while(choice.equals("Y") || choice.equals("y"));
	}
}