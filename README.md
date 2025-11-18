#README  
Author: Deep  

How to run  
The Dockerfile defines a self-contained Java/Maven reference environment.  
Build and run the program using Docker:

$ docker build -t challenge .  
$ docker run --rm -it challenge --auth=<token>  

Feel free to modify the Dockerfile as you see fit.

If Java 21 or later is installed locally, run the program directly for convenience:

$ mvn clean package -DskipTests  
$ java -jar target/cloudkitchen-challenge-1.0-jar-with-dependencies.jar --auth=<token>  

Discard criteria  
When the shelf is full and no ideal storage has room, the system discards the order with the **lowest remaining freshness**.  

Freshness is calculated based on:  
- Time elapsed since the order was placed  
- Whether the order is stored at its ideal temperature (normal decay) or not (double decay rate)  

To ensure efficiency, the shelf is scanned once and a **priority queue** is used to select the least fresh order in **O(log n)** time. This approach ensures minimal waste and optimal freshness across all orders.