import React from "react";
import { useForm } from "react-hook-form";
import { useDispatch, useSelector } from "react-redux";
import { createPromo, updatePromo } from "../../redux/slices/promoSlice"
import { useEffect } from "react";

export default function PromoForm({ existingPromo = null, closeModal }) {
    const dispatch = useDispatch();
    const { register, handleSubmit, reset, setValue } = useForm();
    const { loading } = useSelector((state) => state.promos);

    useEffect(() => {
        if (existingPromo) {
            setValue("promoCode", existingPromo.promoCode);
            setValue("name", existingPromo.name);
            setValue("description", existingPromo.description);
            setValue("discount", existingPromo.discount);
            setValue("expiredDate", new Date(existingPromo.expiredDate).toISOString().split("T")[0]);
        }
    }, [existingPromo, setValue]);

    const formatDate = (isoDate) => {
        const [year, month, day] = isoDate.split("-");
        return `${day}-${month}-${year}`;
    };

    const onSubmit = (data) => {
        const formData = new FormData();
        formData.append("promoCode", data.promoCode);
        formData.append("name", data.name);
        formData.append("description", data.description);
        formData.append("discount", data.discount);
        formData.append("expiredDate", formatDate(data.expiredDate));

        if (existingPromo) {
            formData.append("id", existingPromo.id);
            dispatch(updatePromo({ id: existingPromo.id, formData }))
                .unwrap()
                .then(() => {
                    closeModal(); 
                    reset();
                });
        } else {
            dispatch(createPromo(formData))
                .unwrap()
                .then(() => {
                    closeModal(); 
                    reset();
                });
        }
    };

    return (
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4 p-4 max-w-md mx-auto">
            {/* Form Fields for Promo */}
            <div>
                <label>Promo Code</label>
                <input {...register("promoCode")} className="w-full border p-2 rounded" required />
            </div>
            <div>
                <label>Name</label>
                <input {...register("name")} className="w-full border p-2 rounded" required />
            </div>
            <div>
                <label>Description</label>
                <input {...register("description")} className="w-full border p-2 rounded" required />
            </div>
            <div>
                <label>Discount (%)</label>
                <input type="number" {...register("discount")} className="w-full border p-2 rounded" required />
            </div>
            <div>
                <label>Expired Date</label>
                <input type="date" {...register("expiredDate")} className="w-full border p-2 rounded" required />
            </div>
            <button
                type="submit"
                disabled={loading}
                className="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700"
            >
                {existingPromo ? "Update Promo" : "Create Promo"}
            </button>
        </form>
    );
}



