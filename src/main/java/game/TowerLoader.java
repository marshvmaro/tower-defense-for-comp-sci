package game;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

public class TowerLoader {

    public static TowerRegistry load() {
        InputStream stream = TowerLoader.class
            .getResourceAsStream("/assets/towers.json");

        if (stream == null) {
            throw new RuntimeException("Could not find towers.json");
        }

        Reader reader = new InputStreamReader(stream);

        Gson gson = new Gson();

        return gson.fromJson(reader, TowerRegistry.class);
    }
}