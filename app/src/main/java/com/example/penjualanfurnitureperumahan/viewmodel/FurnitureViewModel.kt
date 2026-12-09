package com.example.penjualanfurnitureperumahan.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.penjualanfurnitureperumahan.model.Furniture
import com.example.penjualanfurnitureperumahan.model.Review
import com.example.penjualanfurnitureperumahan.model.SubmitReviewResult
import com.example.penjualanfurnitureperumahan.repository.FurnitureRepository
import com.example.penjualanfurnitureperumahan.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FurnitureViewModel(private val repository: FurnitureRepository) : ViewModel() {

    private val _furnitureList = MutableLiveData<Resource<List<Furniture>>>()
    val furnitureList: LiveData<Resource<List<Furniture>>> = _furnitureList

    private val _selectedCategory = MutableLiveData("Semua")
    val selectedCategory: LiveData<String> = _selectedCategory

    private val _selectedHouseType = MutableLiveData("Semua Tipe")
    val selectedHouseType: LiveData<String> = _selectedHouseType

    private val _selectedSort = MutableLiveData("default")
    val selectedSort: LiveData<String> = _selectedSort

    private val _priceRange = MutableLiveData<Pair<Long?, Long?>>(Pair(null, null))
    val priceRange: LiveData<Pair<Long?, Long?>> = _priceRange

    private val _wishlistState = MutableLiveData<Resource<List<Furniture>>>()
    val wishlistState: LiveData<Resource<List<Furniture>>> = _wishlistState

    private val _wishlistIds = MutableLiveData<Set<Int>>(emptySet())
    val wishlistIds: LiveData<Set<Int>> = _wishlistIds

    private val _reviewsState = MutableLiveData<Resource<List<Review>>>()
    val reviewsState: LiveData<Resource<List<Review>>> = _reviewsState

    private val _submitReviewState = MutableLiveData<Resource<SubmitReviewResult>?>()
    val submitReviewState: LiveData<Resource<SubmitReviewResult>?> = _submitReviewState

    private var currentSearchQuery: String = ""
    private var searchJob: Job? = null

    init {
        loadFurniture()
        loadWishlist()
    }

    fun loadFurniture() {
        fetchData()
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        fetchData()
    }

    fun setHouseType(houseType: String) {
        _selectedHouseType.value = houseType
        fetchData()
    }

    fun applyFilters(houseType: String, sort: String, minPrice: Long?, maxPrice: Long?) {
        _selectedHouseType.value = houseType
        _selectedSort.value = sort
        _priceRange.value = Pair(minPrice, maxPrice)
        fetchData()
    }

    fun onSearchQueryChanged(query: String) {
        currentSearchQuery = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            fetchData()
        }
    }

    private fun fetchData() {
        val cat = _selectedCategory.value ?: "Semua"
        val house = _selectedHouseType.value ?: "Semua Tipe"
        val sort = _selectedSort.value ?: "default"
        val (minP, maxP) = _priceRange.value ?: Pair(null, null)

        _furnitureList.value = Resource.Loading()
        viewModelScope.launch {
            val result = repository.getFurnitureList(
                category = cat,
                searchQuery = currentSearchQuery,
                houseType = house,
                sort = sort,
                minPrice = minP,
                maxPrice = maxP
            )
            _furnitureList.value = result
        }
    }

    fun loadWishlist() {
        _wishlistState.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.getWishlist()
            _wishlistState.value = res
            if (res is Resource.Success) {
                _wishlistIds.value = (res.data ?: emptyList()).map { it.id }.toSet()
            }
        }
    }

    fun isWishlisted(furnitureId: Int): Boolean {
        return (_wishlistIds.value?.contains(furnitureId) == true) || repository.isWishlisted(furnitureId)
    }

    fun toggleWishlist(furniture: Furniture, onDone: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            val res = repository.toggleWishlist(furniture)
            if (res is Resource.Success) {
                val isFav = res.data == true
                val currentSet = (_wishlistIds.value ?: emptySet()).toMutableSet()
                if (isFav) currentSet.add(furniture.id) else currentSet.remove(furniture.id)
                _wishlistIds.value = currentSet
                loadWishlist()
                onDone?.invoke(isFav)
            }
        }
    }

    fun loadReviews(furnitureId: Int) {
        _reviewsState.value = Resource.Loading()
        viewModelScope.launch {
            _reviewsState.value = repository.getReviews(furnitureId)
        }
    }

    fun submitReview(furnitureId: Int, orderId: String? = null, rating: Int, comment: String) {
        _submitReviewState.value = Resource.Loading()
        viewModelScope.launch {
            val res = repository.submitReview(furnitureId, orderId, rating, comment)
            _submitReviewState.value = res
            if (res is Resource.Success) {
                loadReviews(furnitureId)
            }
        }
    }

    fun resetSubmitReviewState() {
        _submitReviewState.value = null
    }
}
