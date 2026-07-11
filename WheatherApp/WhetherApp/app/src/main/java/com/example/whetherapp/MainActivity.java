package com.example.whetherapp;

import android.os.Bundle;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.airbnb.lottie.LottieAnimationView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "a40c42b62750a24b5fd66e1d63c5fc46";
    private static final String BASE_URL = "https://api.openweathermap.org/data/2.5/weather?q=";

    private TextView cityName, temp, textView5, minTemp, maxTemp, day, date;
    private TextView humidity, windspeed, condition, sunrise, sunset, sea;
    private SearchView searchView;
    private LottieAnimationView lottieAnimationView;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setDayAndDate();
        requestQueue = Volley.newRequestQueue(this);
        fetchWeather("Lahore");

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (!query.trim().isEmpty()) {
                    fetchWeather(query.trim());
                }
                return true;
            }
            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    private void initViews() {
        cityName            = findViewById(R.id.city_name);
        temp                = findViewById(R.id.temp);
        textView5           = findViewById(R.id.textView5);
        minTemp             = findViewById(R.id.min_temp);
        maxTemp             = findViewById(R.id.max_temp);
        day                 = findViewById(R.id.day);
        date                = findViewById(R.id.date);
        humidity            = findViewById(R.id.humidity);
        windspeed           = findViewById(R.id.windspeed);
        condition           = findViewById(R.id.condition);
        sunrise             = findViewById(R.id.sunrise);
        sunset              = findViewById(R.id.sunset);
        sea                 = findViewById(R.id.sea);
        searchView          = findViewById(R.id.searchView);
        lottieAnimationView = findViewById(R.id.lottieAnimationView);
    }

    private void fetchWeather(String city) {
        String url = BASE_URL + city + "&appid=" + API_KEY + "&units=metric";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        cityName.setText(response.getString("name"));

                        JSONObject main = response.getJSONObject("main");
                        double temperature = main.getDouble("temp");
                        double minT = main.getDouble("temp_min");
                        double maxT = main.getDouble("temp_max");
                        int hum = main.getInt("humidity");
                        int seaLevel = main.optInt("sea_level", main.getInt("pressure"));

                        temp.setText(String.format("%.1f °C", temperature));
                        minTemp.setText(String.format("Min: %.1f °C", minT));
                        maxTemp.setText(String.format("Max: %.1f °C", maxT));
                        humidity.setText(hum + "%");
                        sea.setText(seaLevel + " hPa");

                        double wind = response.getJSONObject("wind").getDouble("speed");
                        windspeed.setText(String.format("%.2f m/s", wind));

                        JSONObject weather = response.getJSONArray("weather").getJSONObject(0);
                        String conditionStr = weather.getString("main");
                        condition.setText(conditionStr.toUpperCase());
                        textView5.setText(conditionStr.toUpperCase());

                        JSONObject sys = response.getJSONObject("sys");
                        long sunriseMs = sys.getLong("sunrise") * 1000L;
                        long sunsetMs  = sys.getLong("sunset")  * 1000L;
                        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                        sunrise.setText(sdf.format(new Date(sunriseMs)));
                        sunset.setText(sdf.format(new Date(sunsetMs)));

                        updateAnimation(conditionStr);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(MainActivity.this, "Error reading data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(MainActivity.this, "City not found!", Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }

    private void updateAnimation(String conditionStr) {
        switch (conditionStr.toLowerCase()) {
            case "rain":
            case "drizzle":
            case "thunderstorm":
                lottieAnimationView.setAnimation(R.raw.rain_icon);
                break;
            case "snow":
                lottieAnimationView.setAnimation(R.raw.snow_icon);
                break;
            case "fog":
            case "mist":
            case "haze":
                lottieAnimationView.setAnimation(R.raw.foggy);
                break;
            default: // Clear / Sunny / Clouds
                lottieAnimationView.setAnimation(R.raw.sunny);
                break;
        }
        lottieAnimationView.playAnimation();
    }

    private void setDayAndDate() {
        Date now = new Date();
        day.setText(new SimpleDateFormat("EEEE", Locale.getDefault()).format(now));
        date.setText(new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(now));
    }
}