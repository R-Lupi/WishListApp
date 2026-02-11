package edu.charlotte.WishListApp;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;

import edu.charlotte.WishListApp.databinding.FragmentCreateGiftListBinding;
import edu.charlotte.WishListApp.databinding.ListItemProductBinding;
import edu.charlotte.WishListApp.models.GiftList;
import edu.charlotte.WishListApp.models.GiftListProduct;
import edu.charlotte.WishListApp.models.Product;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CreateGiftListFragment extends Fragment {
    public CreateGiftListFragment() { }

    FragmentCreateGiftListBinding binding;
    ArrayList<Product> mProducts = new ArrayList<>();
    ArrayList<String> selectedTags = new ArrayList<>();
    ProductsAdapter adapter;

    FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final OkHttpClient client = new OkHttpClient();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getProducts();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCreateGiftListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle("Create Gift List");

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        adapter = new ProductsAdapter();
        binding.recyclerView.setAdapter(adapter);

        updateTagsText();

        binding.buttonSelectTags.setOnClickListener(v -> mListener.gotoSelectTags());
        binding.buttonCancel.setOnClickListener(v -> mListener.cancelCreateGiftList());

        binding.buttonSubmit.setOnClickListener(v -> handleSubmit());
    }

    // update tags
    public void updateSelectedTags(ArrayList<String> tags){
        selectedTags.clear();
        selectedTags.addAll(tags);
        updateTagsText();
    }

    private void updateTagsText(){
        if(selectedTags.isEmpty()){
            binding.textViewSelectedTags.setText("Tags: N/A");
        } else {
            binding.textViewSelectedTags.setText("Tags: " + String.join(", ", selectedTags));
        }
    }

    private void getProducts(){
        Request request = new Request.Builder()
                .url("https://www.theappsdr.com/api/giftlists/products")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                getActivity().runOnUiThread(() ->
                        Toast.makeText(getActivity(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if(response.isSuccessful()){
                    String body = response.body().string();
                    try {
                        JSONObject json = new JSONObject(body);
                        JSONArray items = json.getJSONArray("products");

                        mProducts.clear();
                        for (int i = 0; i < items.length(); i++){
                            mProducts.add(new Product(items.getJSONObject(i)));
                        }

                        getActivity().runOnUiThread(() -> {
                            adapter.notifyDataSetChanged();
                            calculateAndDisplayTotal();
                        });

                    } catch (JSONException e) { e.printStackTrace(); }
                }
            }
        });
    }

    // calculate and display cost
    private void calculateAndDisplayTotal(){
        double total = 0;
        for(Product p : mProducts){
            if(p.isSelected()) total += p.getPrice();
        }
        binding.textViewTotalCost.setText(String.format("Total Cost: $%.2f", total));
    }

    // firestore submission
    private void handleSubmit(){
        String name = binding.editTextGiftListName.getText().toString().trim();

        ArrayList<Product> selectedProducts = new ArrayList<>();
        for(Product p : mProducts){
            if(p.isSelected()) selectedProducts.add(p);
        }

        if(name.isEmpty()){
            Toast.makeText(getActivity(), "Enter a name", Toast.LENGTH_SHORT).show();
            return;
        }
        if(selectedTags.isEmpty()){
            Toast.makeText(getActivity(), "Select at least one tag", Toast.LENGTH_SHORT).show();
            return;
        }
        if(selectedProducts.isEmpty()){
            Toast.makeText(getActivity(), "Select at least one product", Toast.LENGTH_SHORT).show();
            return;
        }

        // Build gift list document
        DocumentReference docRef = db.collection("giftlists").document();

        String owner = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();

        double totalCost = 0;
        for(Product p : selectedProducts){
            totalCost += p.getPrice();
        }
        int itemCount = selectedProducts.size();

        GiftList giftList = new GiftList(name, owner, selectedTags, totalCost, itemCount);

        docRef.set(giftList)
                .addOnSuccessListener(unused -> {

                    // add products to subcollection
                    for(Product p : selectedProducts){
                        GiftListProduct glp = new GiftListProduct(p.getName(), p.getPrice(), p.getImg_url());
                        docRef.collection("giftlist-products").add(glp);

                    }

                    Toast.makeText(getActivity(), "Gift List Created!", Toast.LENGTH_SHORT).show();
                    mListener.doneCreateGiftList();
                })
                .addOnFailureListener(e -> Toast.makeText(getActivity(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    // Adapter
    class ProductsAdapter extends RecyclerView.Adapter<ProductsAdapter.ProductViewHolder> {
        @NonNull
        @Override
        public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ProductViewHolder(ListItemProductBinding.inflate(getLayoutInflater(), parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
            holder.setupUI(mProducts.get(position));
        }

        @Override
        public int getItemCount() {
            return mProducts.size();
        }

        class ProductViewHolder extends RecyclerView.ViewHolder {
            ListItemProductBinding itemBinding;
            Product mProduct;

            public ProductViewHolder(ListItemProductBinding itemBinding){
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void setupUI(Product product){
                mProduct = product;

                itemBinding.textViewName.setText(product.getName());
                itemBinding.textViewCostPerItem.setText(String.format("$%.2f", product.getPrice()));

                Picasso.get().load(product.getImg_url()).into(itemBinding.imageViewIcon);

                if(product.isSelected()){
                    itemBinding.imageViewPlusOrMinus.setImageResource(R.drawable.ic_minus);
                } else {
                    itemBinding.imageViewPlusOrMinus.setImageResource(R.drawable.ic_plus);
                }

                itemBinding.imageViewPlusOrMinus.setOnClickListener(v -> {
                    product.setSelected(!product.isSelected());
                    notifyDataSetChanged();
                    calculateAndDisplayTotal();
                });
            }
        }
    }




    CreateGiftListListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (CreateGiftListListener) context;
        } catch (ClassCastException e){
            throw new ClassCastException(context.toString() + " must implement CreateGiftListListener");
        }
    }

    interface CreateGiftListListener {
        void cancelCreateGiftList();
        void doneCreateGiftList();
        void gotoSelectTags();
    }
}
