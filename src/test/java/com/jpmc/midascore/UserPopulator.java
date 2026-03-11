package com.jpmc.midascore;

import com.jpmc.midascore.component.DatabaseConduit;
import com.jpmc.midascore.entity.UserRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserPopulator {
    @Autowired
    private FileLoader fileLoader;

    @Autowired
    private DatabaseConduit databaseConduit;

    public void populate() {
        String[] userLines = fileLoader.loadStrings("/test_data/lkjhgfdsa.hjkl");
        for (String userLine : userLines) {
            if (userLine == null || userLine.isBlank()) {
                continue;
            }
            String[] userData = userLine.split(", ");
            UserRecord user = new UserRecord(userData[0].trim(), Float.parseFloat(userData[1].trim()));
            databaseConduit.save(user);
        }
    }
}
