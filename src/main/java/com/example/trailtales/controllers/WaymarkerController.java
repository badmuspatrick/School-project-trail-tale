package com.example.trailtales.controllers;

import com.example.trailtales.models.Waymarker;
import com.example.trailtales.repositories.WaymarkerCollectionRepository;
import com.example.trailtales.repositories.WaymarkerRepository;
import com.example.trailtales.security.TrailTalesUserDetails;
import com.example.trailtales.services.AccessCodeParser;
import com.example.trailtales.services.ChildMissions;
import com.example.trailtales.services.PointsService;
import com.example.trailtales.services.WaymarkerScanService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.example.trailtales.repositories.WaymarkerViewRepository;

import java.util.Optional;
import java.util.List;

import static com.example.trailtales.services.UserToWaymarkerDistanceCheck.calculateDistanceToWaymarker;

@Controller
public class WaymarkerController {

    private final WaymarkerRepository waymarkerRepository;
    private final WaymarkerViewRepository waymarkerViewRepository;
    private final WaymarkerCollectionRepository waymarkerCollectionRepository;
    private final WaymarkerScanService waymarkerScanService;

    public static final int VALID_DISTANCE_TO_WAYMARKER_IN_METERS = 50;

    public WaymarkerController(WaymarkerRepository waymarkerRepository, WaymarkerViewRepository
                               waymarkerViewRepository, WaymarkerCollectionRepository waymarkerCollectionRepository,
                               WaymarkerScanService waymarkerScanService) {
        this.waymarkerRepository = waymarkerRepository;
        this.waymarkerViewRepository = waymarkerViewRepository;
        this.waymarkerCollectionRepository = waymarkerCollectionRepository;
        this.waymarkerScanService = waymarkerScanService;
    }

    private Waymarker findWaymarker(String accessCode) {
        Optional<Waymarker> result = waymarkerRepository.findWaymarkerByAccessCode(accessCode);

        return result.orElse(null);
    }
    // Add the waymarker and its adult description sections to the page model.update
    private void addWaymarkerToModel(Model model, Waymarker waymarker) {
        model.addAttribute("waymarker", waymarker);

        String description = waymarker.getAdultDescription();
        List<DescriptionSection> sections = new java.util.ArrayList<>();

        if (description != null && !description.isBlank()) {
            for (String block : description.strip().split("\\R(?:\\h*\\R)+")) {
                String[] lines = block.split("\\R", 2);

                if (lines.length == 2) {
                    sections.add(new DescriptionSection(lines[0], lines[1]));
                } else {
                    sections.add(new DescriptionSection("About this waymarker", lines[0]));
                }
            }
        }
        model.addAttribute("adultSections", sections);

        // Task #102: the child description split into short missions for the Child Mode game
        model.addAttribute("childMissions", ChildMissions.fromDescription(waymarker.getDescription()));
        model.addAttribute("pointsPerMission", PointsService.POINTS_PER_CHILD_MISSION);
    }
    public record DescriptionSection(String heading, String text) {}

    @GetMapping("/waymarker/{accessCode}")
    public String showWaymarker(@PathVariable String accessCode, @RequestParam(required = false) Double userLatitude,
                                @RequestParam(required = false) Double userLongitude, Model model,
                                @AuthenticationPrincipal TrailTalesUserDetails currentUser,
                                RedirectAttributes redirectAttributes) {

        Waymarker waymarker = findWaymarker(accessCode);

        if (waymarker == null) {
            return "waymarkerNotFound";
        }

        // Stops the waymarker scan count from double counting when a user is viewing an accessed waymarker page and
        // submits a report, causing the refresh/redirect to count the access again
        if (!model.containsAttribute("reportSuccess") && !model.containsAttribute("reportError")) {
            waymarkerScanService.recordScan(waymarker.getId(), currentUser);
        }

        Boolean isValidProximity = false;

        // The distance can only be measured if the scanner sent the user's location, otherwise they count as too far
        if (userLatitude != null && userLongitude != null) {
            Double userDistanceToWaymarker = calculateDistanceToWaymarker(userLatitude, userLongitude,
                    waymarker.getLatitude(), waymarker.getLongitude());

            if (userDistanceToWaymarker <= VALID_DISTANCE_TO_WAYMARKER_IN_METERS) {
                isValidProximity = true;
            }
        }

        // If the user is too far away and the request is not from an issue report,
        // send them to the regular waymarker page which never collects
        if ((isValidProximity == false) && (!model.containsAttribute("reportSuccess") &&
                !model.containsAttribute("reportError"))) {

            redirectAttributes.addFlashAttribute("proximityError", "You must be within "
                    + VALID_DISTANCE_TO_WAYMARKER_IN_METERS + " meters of this waymarker to collect it.");
            return "redirect:/waymarkers/" + waymarker.getId();
        }

        if (currentUser != null) {
            Boolean hasCollected = waymarkerCollectionRepository.hasCollectedWaymarker(currentUser.getProfile().id(), waymarker.getId());

            // If the user has not collected an accessed waymarker, that waymarker is added to their collection and
            // the points are added to the page's model so it can be displayed
            if (hasCollected == false) {
                waymarkerCollectionRepository.createCollectionRecord(currentUser.getProfile().id(), waymarker.getId());
                model.addAttribute("pointsEarned", PointsService.POINTS_PER_WAYMARKER);
            }

            // Feeds the collection status of the waymarker from the user to the server, allowing the page to display
            // "Collected!" or "Already collected" for example
            model.addAttribute("hasCollected", hasCollected);
        }

        addWaymarkerToModel(model, waymarker);

        // A user should be able to collect if they have access the waymarker through this route
        model.addAttribute("wasFound", true);

        return "waymarker";
    }

    // Lets the scanner check if the user is close enough to collect a waymarker before they submit its code
    @GetMapping("/waymarker/proximity")
    @ResponseBody
    public Boolean isUserNearWaymarker(@RequestParam String accessCode, @RequestParam Double userLatitude,
                                       @RequestParam Double userLongitude) {
        Waymarker waymarker = findWaymarker(accessCode);

        if (waymarker == null) {
            return false;
        }

        Double userDistanceToWaymarker = calculateDistanceToWaymarker(userLatitude, userLongitude,
                waymarker.getLatitude(), waymarker.getLongitude());

        return userDistanceToWaymarker <= VALID_DISTANCE_TO_WAYMARKER_IN_METERS;
    }

    // Separate route for waymarkers for those who have not scanned and instead accessed through the menus
    @GetMapping("/waymarkers/{id}")
    public String viewWaymarker(@PathVariable Integer id, Model model) {
        // Had to make a separate repository - see annotations in the repository.
        Waymarker waymarker = waymarkerViewRepository.findById(id).orElse(null);

        if (waymarker == null) {
            return "waymarkerNotFound";
        }

        addWaymarkerToModel(model, waymarker);
        // A user should NOT be able to collect if they have access the waymarker through this route
        model.addAttribute("wasFound", false);

        return "waymarker";
    }

    @GetMapping("/waymarker")
    @ResponseBody
    public String codeToWaymarker(@RequestParam String accessCodeInput) {

        Waymarker waymarker = findWaymarker(AccessCodeParser.extractAccessCode(accessCodeInput));

        if (waymarker == null) {
            return "";
        }

        return waymarker.getAccessCode();
    }
}
