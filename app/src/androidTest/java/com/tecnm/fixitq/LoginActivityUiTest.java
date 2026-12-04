package com.tecnm.fixitq;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.tecnm.fixitq.ui.LoginActivity;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class LoginActivityUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void pantallaLoginMuestraCamposYPermiteCambiarRol() {
        onView(withId(R.id.etCorreo))
                .perform(typeText("l22140123@itq.edu.mx"), closeSoftKeyboard())
                .check(matches(isDisplayed()));

        onView(withId(R.id.etPassword))
                .perform(typeText("123456"), closeSoftKeyboard())
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnRolAdmin)).perform(click());
        onView(withId(R.id.tvSubtituloAcceso))
                .check(matches(withText("Acceso para Personal de Mantenimiento / Admin (@itq.edu.mx)")));
    }
}