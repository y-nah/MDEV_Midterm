package ph.edu.midterms;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import edu.ph.midterm.R;


public class TaskListFragment extends Fragment {


    private LinearLayout llCompletedItems;
    private TextView tvCompletedLabel;
    private TextView tvExpandIcon;
    private int completedCount = 0;
    private boolean isExpanded = false;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        llCompletedItems = view.findViewById(R.id.ll_completed_items);
        tvCompletedLabel = view.findViewById(R.id.tv_completed_label);
        tvExpandIcon = view.findViewById(R.id.tv_expand_icon);


        // Task 1 - Mdev Figma
        LinearLayout task1 = view.findViewById(R.id.ll_task1);
        CheckBox cb1 = view.findViewById(R.id.cb_task1);
        cb1.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                task1.setVisibility(View.GONE);
                completedCount++;
                tvCompletedLabel.setText("Completed (" + completedCount + ")");
            }
        });


        // Task 2
        LinearLayout task2 = view.findViewById(R.id.ll_task2);
        CheckBox cb2 = view.findViewById(R.id.cb_task2);
        cb2.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                task2.setVisibility(View.GONE);
                completedCount++;
                tvCompletedLabel.setText("Completed (" + completedCount + ")");
            }
        });


        // Expand/collapse completed
        view.findViewById(R.id.ll_completed_header).setOnClickListener(v -> {
            if (isExpanded) {
                llCompletedItems.setVisibility(View.GONE);
                tvExpandIcon.setText("∧");
                isExpanded = false;
            } else {
                llCompletedItems.setVisibility(View.VISIBLE);
                tvExpandIcon.setText("∨");
                isExpanded = true;
            }
        });


        view.findViewById(R.id.iv_settings).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_task_list_to_settings)
        );


        view.findViewById(R.id.fab_add_task).setOnClickListener(v ->
                Navigation.findNavController(view).navigate(R.id.action_task_list_to_add_task)
        );
    }
}

