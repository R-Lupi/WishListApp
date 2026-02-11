package edu.charlotte.WishListApp;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

import edu.charlotte.WishListApp.databinding.FragmentGiftListBinding;
import edu.charlotte.WishListApp.databinding.ListItemGiftlistProductBinding;
import edu.charlotte.WishListApp.models.GiftList;
import edu.charlotte.WishListApp.models.GiftListProduct;

public class GiftListFragment extends Fragment {

    private static final String ARG_PARAM_GIFTLIST_DOCID = "ARG_PARAM_GIFTLIST_DOCID";

    private String mGiftListDocId;
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ListenerRegistration giftListListener;
    private ListenerRegistration productsListener;
    private String currentUserUid;
    private String currentUserName;

    FragmentGiftListBinding binding;
    ArrayList<GiftListProduct> mGiftListProducts = new ArrayList<>();
    GiftlistProductsAdapter adapter;

    GiftListFragment.GiftListListener mListener;

    public GiftListFragment() { }

    public static GiftListFragment newInstance(String giftListDocId) {
        GiftListFragment fragment = new GiftListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM_GIFTLIST_DOCID, giftListDocId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        currentUserUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        currentUserName = FirebaseAuth.getInstance().getCurrentUser().getDisplayName();

        if (getArguments() != null) {
            mGiftListDocId = getArguments().getString(ARG_PARAM_GIFTLIST_DOCID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentGiftListBinding.inflate(inflater, container, false);

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.cancel_menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_cancel){
                    mListener.cancelGiftListDetail();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner());

        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle("Gift List");

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GiftlistProductsAdapter();
        binding.recyclerView.setAdapter(adapter);

        attachGiftListListener();
        attachGiftListProductsListener();
    }


    private void attachGiftListListener() {
        giftListListener = db.collection("giftlists")
                .document(mGiftListDocId)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null || snapshot == null || !snapshot.exists()) return;

                    GiftList list = snapshot.toObject(GiftList.class);

                    if (list == null) return;

                    // Set UI
                    binding.textViewGiftListName.setText(list.getName());
                    binding.textViewCreatedBy.setText("Created by: " + list.getOwner());

                    binding.textViewProgress.setText(
                            String.format("$%.2f out of $%.2f", list.getPledgedAmount(), list.getTotalCost())
                    );

                    binding.progressBar.setMax(100);
                    int percent = (list.getTotalCost() > 0)
                            ? (int)((list.getPledgedAmount() / list.getTotalCost()) * 100)
                            : 0;

                    if (percent > 100) percent = 100;
                    binding.progressBar.setProgress(percent);
                });
    }

    private void attachGiftListProductsListener() {
        productsListener = db.collection("giftlists")
                .document(mGiftListDocId)
                .collection("giftlist-products")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    mGiftListProducts.clear();

                    for (DocumentSnapshot doc : value.getDocuments()) {
                        GiftListProduct product = doc.toObject(GiftListProduct.class);
                        if (product != null) {
                            product.docId = doc.getId();
                            mGiftListProducts.add(product);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    class GiftlistProductsAdapter extends RecyclerView.Adapter<GiftlistProductsAdapter.GiftListProductViewHolder>{

        @NonNull
        @Override
        public GiftListProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ListItemGiftlistProductBinding itemBinding =
                    ListItemGiftlistProductBinding.inflate(getLayoutInflater(), parent, false);
            return new GiftListProductViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull GiftListProductViewHolder holder, int position) {
            holder.setupUI(mGiftListProducts.get(position));
        }

        @Override
        public int getItemCount() {
            return mGiftListProducts.size();
        }

        class GiftListProductViewHolder extends RecyclerView.ViewHolder{
            GiftListProduct mProduct;
            ListItemGiftlistProductBinding itemBinding;

            public GiftListProductViewHolder(ListItemGiftlistProductBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }

            public void setupUI(GiftListProduct product){
                mProduct = product;

                itemBinding.textViewName.setText(product.name);
                itemBinding.textViewCostPerItem.setText(String.format("$%.2f", product.price));

                // pledge logic
                if (product.pledged) {
                    itemBinding.imageViewPlegeOrNot.setImageResource(R.drawable.ic_check_fill);
                    itemBinding.textViewPledgedBy.setText(product.pledgedByName + " pledged");
                } else {
                    itemBinding.imageViewPlegeOrNot.setImageResource(R.drawable.ic_check_not_fill);
                    itemBinding.textViewPledgedBy.setText("Not pledged");
                }

                 Picasso.get().load(product.imageUrl).into(itemBinding.imageViewIcon);

                itemBinding.imageViewPlegeOrNot.setOnClickListener(v -> {
                    handlePledgeClick(product);
                });
            }
        }
    }


    //pledging and unpledging
    private void handlePledgeClick(GiftListProduct product) {

        db.collection("giftlists").document(mGiftListDocId).get()
                .addOnSuccessListener(listSnapshot -> {

                    GiftList list = listSnapshot.toObject(GiftList.class);
                    if (list == null) return;

                    boolean currentUserIsOwner = list.getOwner() != null &&
                            list.getOwner().equals(currentUserName);

                    if (currentUserIsOwner) {
                        Toast.makeText(getContext(), "You cannot pledge your own gift list.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!product.pledged) {
                        pledgeProduct(product);

                    } else {
                        //unpledging
                        if (product.pledgedByUid != null &&
                                product.pledgedByUid.equals(currentUserUid)) {
                            unPledgeProduct(product);
                        } else {
                            Toast.makeText(getContext(), "You cannot un-pledge this item.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void pledgeProduct(GiftListProduct product) {
        db.collection("giftlists")
                .document(mGiftListDocId)
                .collection("giftlist-products")
                .document(product.docId)
                .update(
                        "pledged", true,
                        "pledgedByUid", currentUserUid,
                        "pledgedByName", currentUserName
                );

        // totals
        db.collection("giftlists")
                .document(mGiftListDocId)
                .update("pledgedAmount",
                        com.google.firebase.firestore.FieldValue.increment(product.price));
    }

    private void unPledgeProduct(GiftListProduct product) {
        db.collection("giftlists")
                .document(mGiftListDocId)
                .collection("giftlist-products")
                .document(product.docId)
                .update(
                        "pledged", false,
                        "pledgedByUid", null,
                        "pledgedByName", null
                );

        db.collection("giftlists")
                .document(mGiftListDocId)
                .update("pledgedAmount",
                        com.google.firebase.firestore.FieldValue.increment(-product.price));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (giftListListener != null) giftListListener.remove();
        if (productsListener != null) productsListener.remove();
        binding = null;
    }


    interface GiftListListener{
        void cancelGiftListDetail();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof GiftListListener){
            mListener = (GiftListListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement GiftListListener");
        }
    }
}
