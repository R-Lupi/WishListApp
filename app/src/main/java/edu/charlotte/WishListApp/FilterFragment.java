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

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;

import edu.charlotte.WishListApp.databinding.FragmentFilterBinding;
import edu.charlotte.WishListApp.databinding.ListItemGiftlistBinding;
import edu.charlotte.WishListApp.models.GiftList;

public class FilterFragment extends Fragment {

    ArrayList<String> selectedTags = new ArrayList<>();
    ArrayList<GiftList> mGiftLists = new ArrayList<>();
    GiftlistsAdapter adapter;

    ListenerRegistration filterListener;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    FragmentFilterBinding binding;

    public FilterFragment() {}

    public void updateSelectedTags(ArrayList<String> tags){
        selectedTags.clear();
        selectedTags.addAll(tags);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFilterBinding.inflate(inflater, container, false);

        requireActivity().addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.cancel_menu, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_cancel){
                    mListener.doneFilterGiftlists();
                    return true;
                }
                return false;
            }
        }, getViewLifecycleOwner());

        return binding.getRoot();
    }


    private void attachFilterListener() {

        if (filterListener != null) {
            filterListener.remove();
        }

        if (selectedTags.isEmpty()) {
            filterListener = db.collection("giftlists")
                    .addSnapshotListener((value, error) -> {
                        if (error != null || value == null) return;

                        mGiftLists.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            GiftList gl = doc.toObject(GiftList.class);
                            if (gl != null) {
                                gl.setDocId(doc.getId());
                                mGiftLists.add(gl);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    });

        } else {
            filterListener = db.collection("giftlists")
                    .whereArrayContainsAny("tags", selectedTags)
                    .addSnapshotListener((value, error) -> {
                        if (error != null || value == null) return;

                        mGiftLists.clear();
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            GiftList gl = doc.toObject(GiftList.class);
                            if (gl != null) {
                                gl.setDocId(doc.getId());
                                mGiftLists.add(gl);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    });
        }
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getActivity().setTitle("Filter Gift Lists");

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new GiftlistsAdapter();
        binding.recyclerView.setAdapter(adapter);

        if (selectedTags.isEmpty()) {
            binding.textViewSelectedTags.setText("None (Show All)");
        } else {
            binding.textViewSelectedTags.setText(String.join(", ", selectedTags));
        }

        attachFilterListener();

        binding.buttonClearTags.setOnClickListener(v -> {
            selectedTags.clear();
            binding.textViewSelectedTags.setText("None (Show All)");
            attachFilterListener();
        });

        binding.buttonSelectTags.setOnClickListener(v -> {
            mListener.gotoSelectTags();
        });
    }
    class GiftlistsAdapter extends RecyclerView.Adapter<GiftlistsAdapter.GiftListViewHolder> {

        @NonNull
        @Override
        public GiftListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ListItemGiftlistBinding bindingItem =
                    ListItemGiftlistBinding.inflate(getLayoutInflater(), parent, false);
            return new GiftListViewHolder(bindingItem);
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

            public void setupUI(GiftList giftList) {
                mGiftList = giftList;

                itemBinding.textViewName.setText(giftList.getName());
                itemBinding.textViewCreatedBy.setText(giftList.getOwner());
                itemBinding.textViewNumItems.setText(giftList.getItemCount() + " Items");

                itemBinding.textViewProgress.setText(
                        String.format("$%.2f out of $%.2f",
                                giftList.getPledgedAmount(),
                                giftList.getTotalCost())
                );

                int percent = 0;
                if (giftList.getTotalCost() > 0) {
                    percent = (int)((giftList.getPledgedAmount() / giftList.getTotalCost()) * 100);
                }
                itemBinding.progressBar.setMax(100);
                itemBinding.progressBar.setProgress(percent);

                if (giftList.getTags() == null || giftList.getTags().isEmpty()) {
                    itemBinding.textViewSelectedTags.setText("Tags: N/A");
                } else {
                    itemBinding.textViewSelectedTags.setText("Tags: " + String.join(", ", giftList.getTags()));
                }
            }
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (filterListener != null) filterListener.remove();
        binding = null;
    }


    FilterListener mListener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if(context instanceof FilterListener){
            mListener = (FilterListener) context;
        } else {
            throw new RuntimeException(context.toString() + " must implement FilterListener");
        }
    }

    interface FilterListener{
        void doneFilterGiftlists();
        void gotoSelectTags();
    }
}
