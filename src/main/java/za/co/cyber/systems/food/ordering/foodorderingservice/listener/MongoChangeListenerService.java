package za.co.cyber.systems.food.ordering.foodorderingservice.listener;

import com.mongodb.client.model.changestream.FullDocument;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ChangeStreamEvent;
import org.springframework.data.mongodb.core.ChangeStreamOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import com.mongodb.client.model.changestream.ChangeStreamDocument;
import za.co.cyber.systems.food.ordering.foodorderingservice.model.PlaceOrder;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;

@Service
public class MongoChangeListenerService {

    private final ReactiveMongoTemplate reactiveMongoTemplate;

    public MongoChangeListenerService(ReactiveMongoTemplate reactiveMongoTemplate) {
        this.reactiveMongoTemplate = reactiveMongoTemplate;
    }

    public void listenToOrderStatusChanges() {
        ChangeStreamOptions options = ChangeStreamOptions.builder()
                .filter(Aggregation.newAggregation(
                        match(Criteria.where("updateDescription.updatedFields.orderStatus").exists(true)) // Detect changes to `orderStatus`
                ))
                .fullDocumentLookup(FullDocument.UPDATE_LOOKUP) // Retrieve full updated document
                .build();

        //Flux<ChangeStreamDocument<PlaceOrder>> changeStreamFlux = reactiveMongoTemplate.changeStream(options, PlaceOrder.class);
        Flux<ChangeStreamEvent<PlaceOrder>> changeStreamFlux = reactiveMongoTemplate.changeStream("placeorder", options,PlaceOrder.class);//PlaceOrder.class, options);

        changeStreamFlux.subscribe(
                change -> System.out.println("Order Status Updated: " + change.getBody()),
                error -> System.err.println("Error in Change Stream: " + error.getMessage()),
                () -> System.out.println("Change Stream Completed!")
        );
    }
}

