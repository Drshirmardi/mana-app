package ir.acupuncture.platform.Repository;

import android.app.Activity;
import android.app.Application;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import ir.acupuncture.platform.Interface.APIInterface_Server;
import ir.acupuncture.platform.Model.AllPrice;
import ir.acupuncture.platform.Model.BuyModel;
import ir.acupuncture.platform.Model.Category;
import ir.acupuncture.platform.Model.DataModel.ResponseModel;
import ir.acupuncture.platform.Model.DataModel.TangPain;
import ir.acupuncture.platform.service.APIClient_Server;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class Repository {
    private ArrayList<Category> All_Category_list;
    private ArrayList<TangPain> All_Pain_list;
    private List<ResponseModel> All_method;
    private final Application application;
    private MutableLiveData<BuyModel> mutableLiveData_BuyModel = new MutableLiveData<>();
    private MutableLiveData<AllPrice> mutableLiveData_AllPrice = new MutableLiveData<>();
    private MutableLiveData<ResponseModel> mutableLiveData_AllData = new MutableLiveData<>();
    private MutableLiveData<ArrayList<TangPain>> mutableLiveData_Pain_IN_Category_list = new MutableLiveData<>();
    private MutableLiveData<ArrayList<Category>> mutableLiveData_Category_list = new MutableLiveData<>();
    private final APIInterface_Server apiService = APIClient_Server.getAPIService();

    public Repository(Application application) {
        this.application = application;
    }

    public LiveData<ArrayList<Category>> GetAll_Category_Repository(Activity activity) {
        this.All_Category_list = new ArrayList<>();
        this.apiService.Request_All_Category().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<List<Category>>() { // from class: ir.acupuncture.platform.Repository.Repository.1
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.Observer
            public void onNext(List<Category> list) {
                Repository.this.All_Category_list.addAll(list);
                Repository.this.mutableLiveData_Category_list.setValue(Repository.this.All_Category_list);
            }
        });
        return this.mutableLiveData_Category_list;
    }

    public LiveData<ArrayList<TangPain>> GetAll_Pain_In_Category_Repository(Activity activity) {
        this.All_Pain_list = new ArrayList<>();
        this.apiService.Request_All_Pain_In_Category().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<List<TangPain>>() { // from class: ir.acupuncture.platform.Repository.Repository.2
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.Observer
            public void onNext(List<TangPain> list) {
                Repository.this.All_Pain_list.addAll(list);
                Repository.this.mutableLiveData_Pain_IN_Category_list.setValue(Repository.this.All_Pain_list);
            }
        });
        return this.mutableLiveData_Pain_IN_Category_list;
    }

    public LiveData<ResponseModel> GetAll_Data_Repository(Activity activity) {
        this.apiService.GetAllData().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<ResponseModel>() { // from class: ir.acupuncture.platform.Repository.Repository.3
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.Observer
            public void onNext(ResponseModel responseModel) {
                Repository.this.mutableLiveData_AllData.setValue(responseModel);
            }
        });
        return this.mutableLiveData_AllData;
    }

    public LiveData<AllPrice> Get_PriceApp_Repository(Activity activity) {
        this.apiService.getConf().subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<List<AllPrice>>() { // from class: ir.acupuncture.platform.Repository.Repository.4
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.Observer
            public void onNext(List<AllPrice> list) {
                Repository.this.mutableLiveData_AllPrice.setValue(list.get(0));
            }
        });
        return this.mutableLiveData_AllPrice;
    }

    public LiveData<BuyModel> Send_Buy_Api_Repository(Activity activity, String str) {
        this.apiService.Buy_Request(str).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).unsubscribeOn(Schedulers.io()).subscribe(new Observer<BuyModel>() { // from class: ir.acupuncture.platform.Repository.Repository.5
            @Override // io.reactivex.Observer
            public void onComplete() {
            }

            @Override // io.reactivex.Observer
            public void onError(Throwable th) {
            }

            @Override // io.reactivex.Observer
            public void onSubscribe(Disposable disposable) {
            }

            @Override // io.reactivex.Observer
            public void onNext(BuyModel buyModel) {
                Repository.this.mutableLiveData_BuyModel.setValue(buyModel);
            }
        });
        return this.mutableLiveData_BuyModel;
    }
}
