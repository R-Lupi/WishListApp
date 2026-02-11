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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;

import edu.charlotte.WishListApp.databinding.FragmentGiftListsBinding;
import edu.charlotte.WishListApp.databinding.ListItemGiftlistBinding;
import edu.charlotte.WishListApp.models.GiftList;

public class GiftListsFragment extends Fragment {

    FragmentGiftListsBinding binding;
    ArrayList<GiftList> mGiftLists = new ArrayList<>();
    GiftlistsAdapter adapter;

    FirebaseFirestore db = FirebaseFirestore.getInstance();
    ListenerRegistration giftListListener;

    public GiftListsFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentGiftListsBinding.inflate(inflater, container, false);

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_logout) {
                    mListener.performLogout();
                    return true;
                } else if (item.getItemId() == R.id.action_add) {
                    mListener.gotoAddNewGiftList();
                    return true;
                } else if (item.getItemId() == R.id.action_filter) {
                    mListener.gotoFilterGiftlists();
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
        getActivity().setTitle("Gift Lists");

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GiftlistsAdapter();
        binding.recyclerView.setAdapter(adapter);

        setupGiftListListener();
    }


    private void setupGiftListListener() {
        giftListListener = db.collection("giftlists")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    mGiftLists.clear();

                    for (var doc : value.getDocuments()) {
                        GiftList list = doc.toObject(GiftList.class);
                        list.setDocId(doc.getId());
                        mGiftLists.add(list);
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (giftListListener != null) {
            giftListListener.remove();
        }
    }


    class GiftlistsAdapter extends RecyclerView.Adapter<GiftlistsAdapter.GiftListViewHolder> {

        @NonNull
        @Override
        public GiftListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ListItemGiftlistBinding itemBinding = ListItemGiftlistBinding.inflate(getLayoutInflater(), parent, false);
            return new GiftListViewHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull GiftListViewHolder holder, int position) {
            holder.setupUI(mGiftLists.get(position));
        }

        @Override
        public int getItemCount() {
            return mGiftLists.size();
        }

        class GiftListViewHolder extends RecyclerView.ViewHolder {

            ListItemGiftlistBinding itemBinding;
            GiftList mGiftList;

            public GiftListViewHolder(ListItemGiftlistBinding itemBinding) {
                super(itemBinding.getRoot());
                this.itemBinding = itemBinding;
            }


            public void setupUI(GiftList list) {
                mGiftList = list;

                itemBinding.textViewName.setText(list.name);
                itemBinding.textViewCreatedBy.setText(list.owner);

                itemBinding.textViewNumItems.setText(list.itemCount + " Items");

                itemBinding.textViewProgress.setText(
                        String.format("$%.2f out of $%.2f", list.pledgedAmount, list.totalCost)
                );

                // Tags as comma-separated list
                if (list.tags != null && !list.tags.isEmpty()) {
                    itemBinding.textViewSelectedTags.setText("Tags: " + String.join(", ", list.tags));
                } else {
                    itemBinding.textViewSelectedTags.setText("Tags: N/A");
                }

                itemBinding.progressBar.setMax(100);

                double percent = 0;
                if (list.totalCost > 0) {
                    percent = (list.pledgedAmount / list.totalCost) * 100.0;
                }
                itemBinding.progressBar.setProgress((int) percent);

               itemBinding.getRoot().setOnClickListener(v ->
                       mListener.gotoGiftListDetails(list.getDocId())
                );
            }
        }
    }


    GiftListsListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof GiftListsListener) {
            mListener = (GiftListsListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement GiftListsListener");
        }
    }

    interface GiftListsListener {
        void gotoAddNewGiftList();
        void performLogout();
        void gotoGiftListDetails(String giftListDocId);
        void gotoFilterGiftlists();
    }


}
