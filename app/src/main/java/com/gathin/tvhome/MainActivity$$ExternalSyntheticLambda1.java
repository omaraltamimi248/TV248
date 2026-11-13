package com.gathin.tvhome;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * عامل الخلفية للشاشة الرئيسية: المواقيت والطقس والتنبيهات والمباريات،
 * وتطبيق الخلفية، ونقل التركيز لأول تطبيق.
 * أُعيد بناؤه يدويًا بعد فقدان المصدر — نفس سلوك نسخة 13.5.
 */
public final class MainActivity$$ExternalSyntheticLambda1 implements Runnable {

    private static final String ALADHAN =
            "https://api.aladhan.com/v1/timings/%s?latitude=27.5114&longitude=41.7208&method=4";
    private static final String WEATHER =
            "https://api.open-meteo.com/v1/forecast?latitude=27.5114&longitude=41.7208"
                    + "&current=temperature_2m,weather_code,wind_speed_10m"
                    + "&hourly=precipitation,wind_speed_10m&forecast_days=2&timezone=Asia/Riyadh";

    public final int $r8$classId;
    public final MainActivity f$0;

    public MainActivity$$ExternalSyntheticLambda1(MainActivity mainActivity, int classId) {
        this.$r8$classId = classId;
        this.f$0 = mainActivity;
    }

    @Override
    public final void run() {
        MainActivity a = this.f$0;
        switch (this.$r8$classId) {
            case 0:
                a.refreshWordTexts();
                return;
            case 1:
                refreshSports(a);
                return;
            case 2:
                refreshInfo(a);
                return;
            case 3:
                a.background.setImageResource(MainActivity.BACKGROUNDS[a.bgIndex]);
                a.background.animate().alpha(1.0f).setDuration(420L).start();
                return;
            case 4:
                if (a.firstDock != null) {
                    a.firstDock.requestFocus();
                }
                return;
            default:
                return;
        }
    }

    /** المباريات: اليوم + أمس، ثم إعادة الجدولة حسب وجود مباراة مباشرة. */
    private static void refreshSports(MainActivity a) {
        boolean sportsOn = a.getSharedPreferences("home_ui", 0).getBoolean("sports_on", true);
        ArrayList<String[]> today = sportsOn && SportsSettings.showToday(a)
                ? MainActivity.fetchGames(a, 0) : new ArrayList<>();
        ArrayList<String[]> yesterday = sportsOn && SportsSettings.showYesterday(a)
                ? MainActivity.fetchGames(a, -1) : new ArrayList<>();
        a.infoHandler.post(new MainActivity$$ExternalSyntheticLambda17(a, today, yesterday));
        long delay = a.anyLive ? 60000L : 900000L;
        a.sportsHandler.removeCallbacks(a.sportsTick);
        a.sportsHandler.postDelayed(a.sportsTick, delay);
    }

    /** المواقيت + الطقس + تنبيهات الأرصاد، ثم تحديث الواجهة على الخيط الرئيسي. */
    private static void refreshInfo(MainActivity a) {
        String times = fetchTimes(a);
        ArrayList<String[]> alerts = new ArrayList<>();

        String temp = null;
        String cond = null;
        String wind = null;
        String icon = null;

        try {
            JSONObject om = new JSONObject(MainActivity.httpGet(WEATHER));
            JSONObject current = om.getJSONObject("current");
            int code = current.optInt("weather_code", -1);
            temp = MainActivity.ar((int) Math.round(current.getDouble("temperature_2m")));
            cond = description(code);
            icon = iconFor(code);
            wind = "الرياح " + MainActivity.ar((int) Math.round(current.optDouble("wind_speed_10m", 0))) + " كم/س";

            List<String[]> ncm = a.fetchNcmAlert();
            if (ncm != null && !ncm.isEmpty()) {
                alerts.addAll(ncm);
            }

            String[] hourlyAlert = hourlyAlert(om.optJSONObject("hourly"));
            if (hourlyAlert != null) {
                alerts.add(hourlyAlert);
            }
        } catch (Exception ignored) {
            // بدون شبكة: تبقى القيم السابقة على الشاشة.
        }

        a.infoHandler.post(new MainActivity$$ExternalSyntheticLambda16(
                a, times, alerts, temp, cond, wind, icon));
    }

    private static String fetchTimes(MainActivity a) {
        try {
            String day = new SimpleDateFormat("dd-MM-yyyy", Locale.US).format(new Date());
            JSONObject timings = new JSONObject(MainActivity.httpGet(String.format(ALADHAN, day)))
                    .getJSONObject("data").getJSONObject("timings");
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 5; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                String value = timings.optString(a.PRAYER_KEYS[i], "");
                int sp = value.indexOf(' ');
                sb.append(sp > 0 ? value.substring(0, sp) : value);
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
        }
    }

    /** يبني تنبيه أمطار/رياح من الساعات القادمة إن كان يستحق العرض. */
    private static String[] hourlyAlert(JSONObject hourly) {
        if (hourly == null) {
            return null;
        }
        try {
            JSONArray time = hourly.optJSONArray("time");
            JSONArray rain = hourly.optJSONArray("precipitation");
            JSONArray wind = hourly.optJSONArray("wind_speed_10m");
            if (time == null) {
                return null;
            }

            SimpleDateFormat parser = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US);
            parser.setTimeZone(TimeZone.getTimeZone("Asia/Riyadh"));

            long now = System.currentTimeMillis();
            double maxRain = 0;
            double maxWind = 0;
            int firstIndex = -1;
            int lastIndex = -1;

            for (int i = 0; i < time.length(); i++) {
                long at;
                try {
                    Date d = parser.parse(time.optString(i, ""));
                    if (d == null) {
                        continue;
                    }
                    at = d.getTime();
                } catch (Exception e) {
                    continue;
                }
                if (at < now - 3600000L) {
                    continue;
                }
                double r = rain == null ? 0 : rain.optDouble(i, 0);
                double w = wind == null ? 0 : wind.optDouble(i, 0);
                if (r < 0.5 && w < 40) {
                    if (firstIndex >= 0) {
                        break;
                    }
                    continue;
                }
                if (firstIndex < 0) {
                    firstIndex = i;
                }
                lastIndex = i;
                maxRain = Math.max(maxRain, r);
                maxWind = Math.max(maxWind, w);
            }

            if (firstIndex < 0) {
                return null;
            }

            String title;
            boolean severe = maxRain >= 4;
            if (severe) {
                title = "أمطار غزيرة";
            } else if (maxRain >= 1) {
                title = "أمطار متوسطة";
            } else if (maxRain >= 0.5) {
                title = "أمطار خفيفة";
            } else {
                title = "رياح نشطة وأتربة";
            }

            boolean yellow = !severe && maxWind < 50;
            String level = yellow ? "تنبيه أصفر" : "إنذار برتقالي";
            String color = yellow ? "yellow" : "orange";
            String code = yellow ? "1" : "2";

            String hour = MainActivity.arabicHour(time.optString(lastIndex, ""));
            if (hour != null) {
                hour = hour.replace("صباحاً", "ص").replace("مساءً", "م").replace("ظهراً", "ظ");
            } else {
                hour = "";
            }

            return new String[]{title, level, "حتى " + hour, code, color};
        } catch (Exception e) {
            return null;
        }
    }

    private static String description(int code) {
        if (code == 0) {
            return "صحو";
        }
        if (code <= 2) {
            return "غائم جزئياً";
        }
        if (code == 3) {
            return "غائم";
        }
        if (code == 45 || code == 48) {
            return "ضباب";
        }
        if (code >= 51 && code <= 57) {
            return "رذاذ";
        }
        if (code >= 61 && code <= 67) {
            return "أمطار";
        }
        if (code >= 71 && code <= 77) {
            return "ثلوج";
        }
        if (code >= 80 && code <= 82) {
            return "زخات مطر";
        }
        if (code >= 95) {
            return "عواصف رعدية";
        }
        return "متغير";
    }

    private static String iconFor(int code) {
        if (code == 0) {
            return "☀️";
        }
        if (code <= 2) {
            return "⛅";
        }
        if (code == 3) {
            return "☁️";
        }
        if (code == 45 || code == 48) {
            return "🌫️";
        }
        if (code >= 51 && code <= 67) {
            return "🌧️";
        }
        if (code >= 71 && code <= 77) {
            return "❄️";
        }
        if (code >= 80 && code <= 82) {
            return "🌦️";
        }
        if (code >= 95) {
            return "⛈️";
        }
        return "🌤️";
    }
}
