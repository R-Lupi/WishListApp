package edu.charlotte.WishListApp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

import edu.charlotte.WishListApp.auth.LoginFragment;
import edu.charlotte.WishListApp.auth.RegisterFragment;

public class MainActivity extends AppCompatActivity implements LoginFragment.LoginListener, RegisterFragment.SignUpListener,
        GiftListsFragment.GiftListsListener, CreateGiftListFragment.CreateGiftListListener, GiftListFragment.GiftListListener,
        TagsFragment.TagsListener, FilterFragment.FilterListener {
    FirebaseAuth mAuth = FirebaseAuth.getInstance();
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

        if(mAuth.getCurrentUser() == null){
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.containerView, new LoginFragment())
                    .commit();
        } else {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.containerView, new GiftListsFragment())
                    .commit();
        }
    }

    @Override
    public void createNewAccount() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new RegisterFragment())
                .commit();
    }

    @Override
    public void login() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new LoginFragment())
                .commit();
    }

    @Override
    public void authCompleted() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new GiftListsFragment())
                .commit();
    }

    @Override
    public void gotoAddNewGiftList() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new CreateGiftListFragment(), "add-giftlist-fragment")
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void performLogout() {
        mAuth.signOut();
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new LoginFragment())
                .commit();
    }

    @Override
    public void gotoGiftListDetails(String giftListDocId) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, GiftListFragment.newInstance(giftListDocId))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void gotoFilterGiftlists() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new FilterFragment(), "filter-fragment")
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void cancelCreateGiftList() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void doneCreateGiftList() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void doneFilterGiftlists() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void gotoSelectTags() {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.containerView, new TagsFragment())
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void cancelGiftListDetail() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onTagsSelected(ArrayList<String> selectedTags) {
        //"add-giftlist-fragment"
        CreateGiftListFragment fragment = (CreateGiftListFragment) getSupportFragmentManager().findFragmentByTag("add-giftlist-fragment");
        if(fragment != null){
            fragment.updateSelectedTags(selectedTags);
            getSupportFragmentManager().popBackStack();
            return;
        }

        //"filter-fragment"
        FilterFragment filterFragment = (FilterFragment) getSupportFragmentManager().findFragmentByTag("filter-fragment");
        if(filterFragment != null){
            filterFragment.updateSelectedTags(selectedTags);
            getSupportFragmentManager().popBackStack();
            return;
        }
    }

    @Override
    public void onCancelTagSelection() {
        getSupportFragmentManager().popBackStack();
    }
}






