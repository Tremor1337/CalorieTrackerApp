package com.example.calorietrackerapp

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.calorietrackerapp.data.DatabaseHelper
import com.example.calorietrackerapp.data.FoodEntry
import com.example.calorietrackerapp.viewmodel.ScanFoodViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.IOException

class ScanFoodFragment : Fragment() {

    private lateinit var mlProcessor: MLProcessor
    private lateinit var foodImageView: ImageView
    private lateinit var foodTextView: TextView
    private lateinit var additionalInfoButton: Button
    private lateinit var additionalInfoTextView: TextView
    private lateinit var scanCameraButton: Button
    private lateinit var scanGalleryButton: Button
    private lateinit var progressBar: ProgressBar

    private val REQUEST_IMAGE_CAPTURE = 1
    private val REQUEST_IMAGE_PICK = 2
    private val REQUEST_CAMERA_PERMISSION = 100
    private lateinit var photoFile: File
    private var photoUri: Uri? = null

    private lateinit var databaseHelper: DatabaseHelper

    // Use the shared ViewModel for the fragment
    private val scanFoodViewModel: ScanFoodViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_scan_food, container, false)

        mlProcessor = MLProcessor(requireContext())
        databaseHelper = DatabaseHelper(requireContext())

        foodImageView = view.findViewById(R.id.foodImageView)
        foodTextView = view.findViewById(R.id.foodTextView)
        additionalInfoButton = view.findViewById(R.id.additionalInfoButton)
        additionalInfoTextView = view.findViewById(R.id.additionalInfoTextView)
        scanCameraButton = view.findViewById(R.id.scanCameraButton)
        scanGalleryButton = view.findViewById(R.id.scanGalleryButton)
        progressBar = view.findViewById(R.id.progressBar)

        // Hide UI elements initially
        foodImageView.visibility = View.GONE
        additionalInfoTextView.visibility = View.GONE
        progressBar.visibility = View.GONE
        foodTextView.text = ""  // ✅ Remove initial placeholder text

        // Observe LiveData from ViewModel
        scanFoodViewModel.foodName.observe(viewLifecycleOwner) { foodName ->
            foodTextView.text = foodName
        }

        scanFoodViewModel.calories.observe(viewLifecycleOwner) { calorieInfo ->
            foodTextView.text = calorieInfo
        }

        scanFoodViewModel.foodImageUri.observe(viewLifecycleOwner) { imageUri ->
            if (imageUri.isNotEmpty()) {
                // Optionally load image from URI
                foodImageView.setImageURI(Uri.parse(imageUri))
                foodImageView.visibility = View.VISIBLE
            }
        }

        scanCameraButton.setOnClickListener { checkCameraPermissionAndCapture() }
        scanGalleryButton.setOnClickListener { dispatchPickImageIntent() }

        additionalInfoButton.setOnClickListener {
            if (additionalInfoTextView.visibility == View.GONE) {
                additionalInfoTextView.visibility = View.VISIBLE
                additionalInfoButton.text = "Hide Additional Info"
            } else {
                additionalInfoTextView.visibility = View.GONE
                additionalInfoButton.text = "Show More Info"
            }
        }

        return view
    }

    private fun checkCameraPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CAMERA_PERMISSION && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            dispatchTakePictureIntent()
        } else {
            Toast.makeText(requireContext(), "Camera permission is required!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        photoFile = File(requireContext().cacheDir, "captured_photo.jpg")
        photoUri = FileProvider.getUriForFile(requireContext(), "com.example.calorietrackerapp.provider", photoFile)
        takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri)
        startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
    }

    private fun dispatchPickImageIntent() {
        val pickPhotoIntent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(pickPhotoIntent, REQUEST_IMAGE_PICK)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                REQUEST_IMAGE_CAPTURE -> {
                    photoUri?.let { processCapturedImage(it) }
                }
                REQUEST_IMAGE_PICK -> {
                    val imageUri: Uri? = data?.data
                    imageUri?.let { processGalleryImage(it) }
                }
            }
        }
    }

    @SuppressLint("NewApi")
    private fun processCapturedImage(imageUri: Uri) {
        try {
            val source = ImageDecoder.createSource(requireActivity().contentResolver, imageUri)
            val bitmap = ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, true)
            processImage(bitmap, imageUri.toString())
        } catch (e: IOException) {
            e.printStackTrace()
            foodTextView.text = "Error loading image"
        }
    }

    @SuppressLint("NewApi")
    private fun processGalleryImage(imageUri: Uri) {
        try {
            val source = ImageDecoder.createSource(requireActivity().contentResolver, imageUri)
            val bitmap = ImageDecoder.decodeBitmap(source).copy(Bitmap.Config.ARGB_8888, true)
            processImage(bitmap, imageUri.toString())
        } catch (e: IOException) {
            e.printStackTrace()
            foodTextView.text = "Error loading image"
        }
    }

    private fun processImage(bitmap: Bitmap, imageUri: String) {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        foodImageView.setImageBitmap(resizedBitmap)
        foodImageView.visibility = View.VISIBLE
        foodTextView.text = "" // Clear placeholder text

        additionalInfoButton.visibility = View.GONE
        additionalInfoTextView.visibility = View.GONE
        progressBar.visibility = View.VISIBLE // Show loading indicator

        val detectedFood = mlProcessor.classifyFood(resizedBitmap)

        if (detectedFood.isNotEmpty()) {
            USDAFoodAPI.fetchFoodId(detectedFood) { fdcId, detectedFoodName ->

                if (fdcId != null) {
                    USDAFoodAPI.fetchCalories(fdcId) { calorieInfo, nutritionDetails ->

                        activity?.runOnUiThread {
                            progressBar.visibility = View.GONE

                            if (detectedFoodName.isNotEmpty() && calorieInfo.isNotEmpty()) {
                                // Use ViewModel to store data
                                scanFoodViewModel.setFoodDetails(detectedFoodName, calorieInfo, imageUri)
                                saveFoodEntryToDatabase(detectedFoodName, calorieInfo)

                                // Show additional info if available
                                if (nutritionDetails.isNotEmpty()) {
                                    additionalInfoTextView.text = nutritionDetails
                                    additionalInfoButton.visibility = View.VISIBLE
                                }
                            } else {
                                showError("Calorie data not found. Try another image.")
                            }
                        }
                    }
                } else {
                    activity?.runOnUiThread {
                        showError("Food not recognized in USDA database.")
                    }
                }
            }
        } else {
            activity?.runOnUiThread {
                showError("No food detected. Try again with a clearer image.")
            }
        }
    }

    private fun showError(message: String) {
        foodTextView.text = message
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        progressBar.visibility = View.GONE
    }

    private fun saveFoodEntryToDatabase(foodName: String, calorieInfo: String) {
        val regex = Regex("([0-9]+\\.?[0-9]*)")
        val numbers = regex.findAll(calorieInfo).map { it.value.toDoubleOrNull() ?: 0.0 }.toList()

        val calories: Double = numbers.getOrNull(0) ?: 0.0
        val servingSize: Double = numbers.getOrNull(1) ?: 0.0
        val servingUnit: String = if (calorieInfo.contains("g", ignoreCase = true)) "g" else "serving"

        val foodEntry = FoodEntry(
            id = 0,
            foodName = foodName,
            calories = calories,
            servingSize = servingSize,
            servingUnit = servingUnit
        )

        lifecycleScope.launch(Dispatchers.IO) {
            databaseHelper.insertFoodEntry(foodEntry)
        }
    }
}
