package game;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import com.google.gson.Gson;

public class TowerLoader {

    public static TowerRegistry load() {
    InputStream stream = TowerLoader.class
        .getResourceAsStream("/assets/towers.json");

    if (stream == null) {
        throw new RuntimeException("Could not find towers.json");
    }

    Reader reader = new InputStreamReader(stream);

    Gson gson = new Gson();

    TowerRegistry registry = gson.fromJson(reader, TowerRegistry.class);

    System.out.println("Registry: " + registry);
    System.out.println("Towers: " + registry.getTowers());

    return registry;
}
}