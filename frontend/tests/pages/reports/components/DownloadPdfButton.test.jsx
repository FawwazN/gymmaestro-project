import { render, screen, fireEvent } from "@testing-library/react";
import { Provider } from "react-redux";
import configureStore from "redux-mock-store";
import thunk from "redux-thunk";
import DownloadReports, { ScheduleDownload, PresenceDownload, FinanceDownload } from "../../../../src/pages/reports/components/DownloadPdfButton";
import { downloadSchedulePdf, downloadPresencePdf, downloadFinancePdf } from "../../../../src/redux/slices/reportSlice";
import { describe } from "vitest";
import { beforeEach } from "vitest";
import { vi } from "vitest";
import { test } from "vitest";
import { expect } from "vitest";

const middlewares = [thunk];
const mockStore = configureStore(middlewares);

describe("DownloadPdfButton Component", () => {
    let store;

    beforeEach(() => {
        store = mockStore({
            reports: {
                downloadingPdf: false,
                currentDownloadType: null,
                error: null,
            },
        });
        store.dispatch = vi.fn();
    });

    test("renders ScheduleDownload button and dispatches download action on click", () => {
        render(
            <Provider store={store}>
                <ScheduleDownload />
            </Provider>
        );

        const button = screen.getByText("Schedule Report");
        expect(button).toBeInTheDocument();

        fireEvent.click(button);
        expect(store.dispatch).toHaveBeenCalledWith(downloadSchedulePdf());
    });

    test("renders PresenceDownload button and dispatches download action on click", () => {
        render(
            <Provider store={store}>
                <PresenceDownload />
            </Provider>
        );

        const button = screen.getByText("Presence Report");
        expect(button).toBeInTheDocument();

        fireEvent.click(button);
        expect(store.dispatch).toHaveBeenCalledWith(downloadPresencePdf());
    });

    test("renders FinanceDownload button and dispatches download action on click", () => {
        render(
            <Provider store={store}>
                <FinanceDownload />
            </Provider>
        );

        const button = screen.getByText("Finance Report");
        expect(button).toBeInTheDocument();

        fireEvent.click(button);
        expect(store.dispatch).toHaveBeenCalledWith(downloadFinancePdf());
    });

    test("renders all download buttons in DownloadReports component", () => {
        render(
            <Provider store={store}>
                <DownloadReports />
            </Provider>
        );

        expect(screen.getByText("Schedule Report")).toBeInTheDocument();
        expect(screen.getByText("Presence Report")).toBeInTheDocument();
        expect(screen.getByText("Finance Report")).toBeInTheDocument();
    });

    test("renders only the specified type in DownloadReports component", () => {
        render(
            <Provider store={store}>
                <DownloadReports type="schedule" />
            </Provider>
        );

        expect(screen.getByText("Schedule Report")).toBeInTheDocument();
        expect(screen.queryByText("Presence Report")).not.toBeInTheDocument();
        expect(screen.queryByText("Finance Report")).not.toBeInTheDocument();
    });
});