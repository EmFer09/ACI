package com.aci.agendacultural;

import android.graphics.Color;
import android.graphics.Outline;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.view.ViewOutlineProvider;
import android.widget.TextView;

import com.aci.agendacultural.adapter.EventosAdapter;
import com.aci.agendacultural.api.ApiService;
import com.aci.agendacultural.api.RetrofitClient;
import com.aci.agendacultural.model.Eventos;
import com.kizitonwose.calendar.core.DayPosition;
import com.kizitonwose.calendar.view.ViewContainer;
import com.kizitonwose.calendar.core.CalendarDay;
import com.kizitonwose.calendar.view.CalendarView;
import com.kizitonwose.calendar.view.MonthDayBinder;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.DayOfWeek;
import java.util.Locale;

import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;

import com.kizitonwose.calendar.core.CalendarMonth;
import com.kizitonwose.calendar.view.MonthHeaderFooterBinder;
import java.time.format.DateTimeFormatter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CalendarioFragment extends Fragment {

    private List<Eventos> listaEventos;
    private ApiService apiService;
    private CalendarView calendarView;

    public CalendarioFragment() {
        // Required empty public constructor
    }

    // cargar eventos por fecha
    private void cargarEventos() {
        Call<List<Eventos>> filtro = apiService.findAll();

        filtro.enqueue(new Callback<List<Eventos>>() {
            @Override
            public void onResponse(Call<List<Eventos>> call, Response<List<Eventos>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    listaEventos.clear();
                    listaEventos.addAll(response.body());

                    calendarView.notifyCalendarChanged();

                    // indico cómo mostrar los marcadores en el calendario en el dayview
                }
            }
            @Override
            public void onFailure(Call<List<Eventos>> call, Throwable throwable) {
                throwable.printStackTrace();
            }
        });
    }
    // metodo para filtrar por fecha que usaré en el dialog de la lista
    private List<Eventos> filtrarEventosPorFecha(LocalDate fecha) {
        List<Eventos> eventosDia = new ArrayList<>();

        for (Eventos evento : listaEventos) {
            if (eventoFecha(evento, fecha)) { // usa el metodo antes creado que mira si las exposiciones coinciden con la fecha seleccionada
                eventosDia.add(evento);
            } else if (evento.getCategoria().equals("película") && fecha.isEqual(LocalDate.parse((evento.getFechaInicio())))) {
                eventosDia.add(evento);
            }
        }
        return eventosDia;
    }

    // para comprobar si una fecha está entre las fechas de las exposiciones
    private boolean eventoFecha(Eventos evento, LocalDate fecha) {

        if (evento.getCategoria().equals("expo")) {

            LocalDate inicio = LocalDate.parse(evento.getFechaInicio());

            // hay una exposición en la fCanal que no tiene fecha final y causaba Fatal exception entonces lo trato en un bucle if
            if (evento.getFechaFinal() != null) {
                LocalDate fFinal = LocalDate.parse(evento.getFechaFinal());

                return !fecha.isBefore(inicio) && !fecha.isAfter(fFinal);
            } else {
                return !fecha.isBefore(inicio) ;
            }
        }
        return false;
    }

    // cargar la view del fragment
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_calendario, container, false);
    }

    // configuración del calendario
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listaEventos = new ArrayList<>();

        RetrofitClient retrofitClient = new RetrofitClient(requireContext());
        apiService = retrofitClient.getApi();

        calendarView = view.findViewById(R.id.calendarView);

        // para que el calendario tenga las esquinas redondeadas
        ViewOutlineProvider provider = new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                int cornerRadius = 30; // Radius in pixels
                // Set round rect with the specified radius
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerRadius);
            }
        };

        calendarView.setOutlineProvider(provider);
        calendarView.setClipToOutline(true);

        Locale locale = new Locale("es", "ES");

        DayOfWeek firstDayOfWeek = DayOfWeek.MONDAY;
        List<DayOfWeek> daysOfWeek = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            daysOfWeek.add(firstDayOfWeek.plus(i));
        }

        calendarView.setDayBinder(new MonthDayBinder<DayViewContainer>() {

            @Override
            public DayViewContainer create(View view) {
                return new DayViewContainer(view);
            }

            @Override
            public void bind(DayViewContainer container, CalendarDay day) {

                // mostrar el número del día
                container.textView.setText(
                        String.valueOf(day.getDate().getDayOfMonth())
                );

                // mostrar los días de otros meses de otro color
                if (day.getPosition() == DayPosition.MonthDate) {
                    container.textView.setTextColor(Color.BLACK);
                } else {
                    container.textView.setTextColor(Color.LTGRAY);
                }

                container.fecha = day.getDate();

                // pongo un onClickListener para que al seleccionar un día se abra el dialog con los eventos de ese día
                container.vistaDia.setOnClickListener(v -> {
                    List<Eventos> eventosDia = filtrarEventosPorFecha(container.fecha);

                    ListaEventosDialogFragment dialog = ListaEventosDialogFragment.newInstance(container.fecha);

                    dialog.show(getParentFragmentManager(), ListaEventosDialogFragment.TAG);
                });

                // ahora trato los marcadores para que rellenen de la manera que les toque según su categoría, aquí uso el metodo creado más arriba que ya filtra por categoría
                LocalDate fecha = day.getDate();

                for (Eventos evento : listaEventos) {
                    if (eventoFecha(evento, fecha)) {
                            container.marcadorExposicion.setVisibility(View.VISIBLE);
                        } else if (fecha.isEqual(LocalDate.parse(evento.getFechaInicio()))) {
                            container.marcadorPelicula.setVisibility(View.VISIBLE);
                        }
                    }
                }
        });

        calendarView.setMonthHeaderBinder(
                new MonthHeaderFooterBinder<MonthViewContainer>() {

                    @Override
                    public MonthViewContainer create(View view) {
                        return new MonthViewContainer(view);
                    }

                    @Override
                    public void bind(MonthViewContainer container, CalendarMonth data) {

                        // Mostrar mes y año
                        DateTimeFormatter formatter =
                                DateTimeFormatter.ofPattern("MMMM yyyy", locale);

                        String month = data.getYearMonth()
                                .format(formatter)
                                .toUpperCase(locale);

                        container.monthTitle.setText(month);

                        // Rellenar los nombres de los días
                        for (int i = 0; i < 7; i++) {

                            TextView textView = (TextView)
                                    container.titlesContainer.getChildAt(i);

                            DayOfWeek day = daysOfWeek.get(i);

                            String title = day.getDisplayName(
                                    TextStyle.SHORT, locale
                            );

                            textView.setText(title);
                        }
                    }
                });

        YearMonth currentMonth = YearMonth.now();

        YearMonth startMonth = currentMonth.minusMonths(12);
        YearMonth endMonth = currentMonth.plusMonths(12);

        calendarView.setup(startMonth, endMonth, daysOfWeek.get(0));

        calendarView.scrollToMonth(currentMonth);
        cargarEventos();
    }
    public static class MonthViewContainer extends ViewContainer {

        TextView monthTitle;
        ViewGroup titlesContainer;

        public MonthViewContainer(View view) {
            super(view);

            monthTitle = view.findViewById(R.id.monthTitle);
            titlesContainer = view.findViewById(R.id.titlesContainer);
        }
    }

    // Contenedor de cada casilla del calendario
    public static class DayViewContainer extends ViewContainer {

        TextView textView;
        View marcadorPelicula;
        View marcadorExposicion;
        View vistaDia;
        LocalDate fecha;

        public DayViewContainer(View view) {
            super(view);

            vistaDia = view;

            textView = view.findViewById(R.id.calendarDayText);
            marcadorPelicula = view.findViewById(R.id.marcadorPelis);
            marcadorExposicion = view.findViewById(R.id.marcadorExpos);

        }
    }



}