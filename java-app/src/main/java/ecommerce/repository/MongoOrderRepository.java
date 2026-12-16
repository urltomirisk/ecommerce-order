package ecommerce.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import ecommerce.model.Order;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MongoOrderRepository implements OrderRepository {
    private final MongoCollection<Document> collection;

    public MongoOrderRepository(String uri, String databaseName, String collectionName) {
        MongoClient client = MongoClients.create(uri);
        this.collection = client.getDatabase(databaseName).getCollection(collectionName);
    }

    private int nextId() {
        Document last = collection.find().sort(Sorts.descending("id")).first();
        if (last == null) {
            return 1;
        }
        return last.getInteger("id") + 1;
    }

    private Order mapDocument(Document doc) {
        Number price = doc.get("totalPrice", Number.class);
        return new Order(
                doc.getInteger("id"),
                doc.getString("customerName"),
                doc.getString("product"),
                price == null ? 0.0 : price.doubleValue()
        );
    }

    @Override
    public Order create(Order order) {
        try {
            order.setId(nextId());
            Document doc = new Document("id", order.getId())
                    .append("customerName", order.getCustomerName())
                    .append("product", order.getProduct())
                    .append("totalPrice", order.getTotalPrice());
            collection.insertOne(doc);
            return order;
        } catch (RuntimeException e) {
            throw new RuntimeException("MongoDB create error: " + e.getMessage(), e);
        }
    }

    @Override
    public Order getById(int id) {
        try {
            Document doc = collection.find(Filters.eq("id", id)).first();
            return doc == null ? null : mapDocument(doc);
        } catch (RuntimeException e) {
            throw new RuntimeException("MongoDB getById error: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Order> getAll() {
        try {
            List<Order> orders = new ArrayList<>();
            for (Document doc : collection.find().sort(Sorts.ascending("id"))) {
                orders.add(mapDocument(doc));
            }
            return orders;
        } catch (RuntimeException e) {
            throw new RuntimeException("MongoDB getAll error: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean update(Order order) {
        try {
            return collection.updateOne(
                    Filters.eq("id", order.getId()),
                    Updates.combine(
                            Updates.set("customerName", order.getCustomerName()),
                            Updates.set("product", order.getProduct()),
                            Updates.set("totalPrice", order.getTotalPrice())
                    )
            ).getMatchedCount() > 0;
        } catch (RuntimeException e) {
            throw new RuntimeException("MongoDB update error: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(int id) {
        try {
            return collection.deleteOne(Filters.eq("id", id)).getDeletedCount() > 0;
        } catch (RuntimeException e) {
            throw new RuntimeException("MongoDB delete error: " + e.getMessage(), e);
        }
    }
}