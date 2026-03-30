package ph.edu.midterms;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.Calendar;

import edu.ph.midterm.R;

public class TaskListFragment extends Fragment {

    private LinearLayout llCompletedItems;
    private LinearLayout llTasksContainer;
    private LinearLayout bottomAddBar;
    private EditText etNewTask;
    private TextView tvCompletedLabel;
    private TextView tvExpandIcon;
    private TextView tvStarIcon;
    private TextView tvTimeIcon;

    private int completedCount = 2;
    private boolean isExpanded = false;
    private boolean isFavorite = false;
    private String selectedDateTime = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        llCompletedItems = view.findViewById(R.id.ll_completed_items);
        llTasksContainer = view.findViewById(R.id.ll_tasks_container);
        tvCompletedLabel = view.findViewById(R.id.tv_completed_label);
        tvExpandIcon     = view.findViewById(R.id.tv_expand_icon);
        bottomAddBar     = view.findViewById(R.id.bottom_add_bar);
        etNewTask        = view.findViewById(R.id.et_new_task);
        tvStarIcon       = view.findViewById(R.id.tv_star_icon);
        tvTimeIcon       = view.findViewById(R.id.tv_time_icon);

        tvCompletedLabel.setText("Completed (" + completedCount + ")");

        setupExistingTask(view, R.id.ll_task1, R.id.cb_task1, "Mdev Figma");
        setupExistingTask(view, R.id.ll_task2, R.id.cb_task2, "LWR Assignment");

        // Expand/collapse completed
        view.findViewById(R.id.ll_completed_header).setOnClickListener(v -> {
            if (isExpanded) {
                llCompletedItems.setVisibility(View.GONE);
                tvExpandIcon.setText("∧");
            } else {
                llCompletedItems.setVisibility(View.VISIBLE);
                tvExpandIcon.setText("∨");
            }
            isExpanded = !isExpanded;
        });

        // FAB opens bottom bar
        view.findViewById(R.id.fab_add_task).setOnClickListener(v -> {
            isFavorite = false;
            selectedDateTime = null;
            tvStarIcon.setText("☆");
            tvStarIcon.setTextColor(0xFF2C2C2C);
            tvTimeIcon.setTextColor(0xFF2C2C2C);
            etNewTask.setText("");
            bottomAddBar.setVisibility(View.VISIBLE);
            etNewTask.requestFocus();
            showKeyboard(etNewTask);
        });

        // Save button
        view.findViewById(R.id.tv_save).setOnClickListener(v -> {
            String title = etNewTask.getText().toString().trim();
            if (!TextUtils.isEmpty(title)) {
                addTaskToList(title, isFavorite, selectedDateTime);
                etNewTask.setText("");
            }
            bottomAddBar.setVisibility(View.GONE);
            hideKeyboard();
        });

        // Details icon
        view.findViewById(R.id.tv_details_icon).setOnClickListener(v ->
                showDetailsSheet());

        // Time icon
        tvTimeIcon.setOnClickListener(v -> showDateTimePicker());

        // Star icon
        tvStarIcon.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            if (isFavorite) {
                tvStarIcon.setText("★");
                tvStarIcon.setTextColor(0xFF4A90D9);
            } else {
                tvStarIcon.setText("☆");
                tvStarIcon.setTextColor(0xFF2C2C2C);
            }
        });

        // Settings
        view.findViewById(R.id.iv_settings).setOnClickListener(v ->
                Navigation.findNavController(view)
                        .navigate(R.id.action_task_list_to_settings));
    }

    private void showDetailsSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(getContext())
                .inflate(R.layout.sheet_task_details, null);
        sheet.setContentView(sheetView);

        sheetView.findViewById(R.id.tv_done_details).setOnClickListener(v ->
                sheet.dismiss());

        sheet.show();
    }

    private void showDateTimePicker() {
        Calendar cal = Calendar.getInstance();

        DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                (dateView, year, month, day) -> {
                    TimePickerDialog timePicker = new TimePickerDialog(requireContext(),
                            (timeView, hour, minute) -> {
                                selectedDateTime = String.format(
                                        "%d/%d/%d %02d:%02d",
                                        day, month + 1, year, hour, minute);
                                tvTimeIcon.setTextColor(0xFF4A90D9);
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            false);
                    timePicker.show();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        datePicker.show();
    }

    private void setupExistingTask(View root, int layoutId, int checkboxId, String taskTitle) {
        LinearLayout taskRow = root.findViewById(layoutId);
        CheckBox cb = root.findViewById(checkboxId);
        cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                taskRow.setVisibility(View.GONE);
                completedCount++;
                tvCompletedLabel.setText("Completed (" + completedCount + ")");
                addToCompleted(taskTitle);
            }
        });
    }

    private void addTaskToList(String title, boolean favorite, String dateTime) {
        View taskRow = LayoutInflater.from(getContext())
                .inflate(R.layout.item_task, llTasksContainer, false);

        TextView tvTaskTitle = taskRow.findViewById(R.id.tv_task_title);
        TextView tvDueDate   = taskRow.findViewById(R.id.tv_due_date);
        TextView tvStar      = taskRow.findViewById(R.id.tv_task_star);
        CheckBox cb          = taskRow.findViewById(R.id.cb_task);

        tvTaskTitle.setText(title);

        if (dateTime != null) {
            tvDueDate.setVisibility(View.VISIBLE);
            tvDueDate.setText("🕐 " + dateTime);
        } else {
            tvDueDate.setVisibility(View.GONE);
        }

        if (favorite) {
            tvStar.setText("★");
            tvStar.setTextColor(0xFF4A90D9);
        }

        cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                taskRow.setVisibility(View.GONE);
                completedCount++;
                tvCompletedLabel.setText("Completed (" + completedCount + ")");
                addToCompleted(title);
            }
        });

        addDivider(llTasksContainer);
        llTasksContainer.addView(taskRow);
    }

    private void addToCompleted(String title) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
                "EEE, d MMM yyyy", java.util.Locale.getDefault());
        String dateStr = "Completed: " + sdf.format(new java.util.Date());

        View completedRow = LayoutInflater.from(getContext())
                .inflate(R.layout.item_completed_task, llCompletedItems, false);

        ((TextView) completedRow.findViewById(R.id.tv_completed_title)).setText(title);
        ((TextView) completedRow.findViewById(R.id.tv_completed_date)).setText(dateStr);

        addDivider(llCompletedItems);
        llCompletedItems.addView(completedRow);

        if (!isExpanded) {
            llCompletedItems.setVisibility(View.VISIBLE);
            tvExpandIcon.setText("∨");
            isExpanded = true;
        }
    }

    private void addDivider(LinearLayout parent) {
        View divider = new View(getContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.setMarginStart(40);
        divider.setLayoutParams(params);
        divider.setBackgroundColor(0xFFCCCCCC);
        parent.addView(divider);
    }

    private void showKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        View focused = requireActivity().getCurrentFocus();
        if (focused != null) imm.hideSoftInputFromWindow(focused.getWindowToken(), 0);
    }
}